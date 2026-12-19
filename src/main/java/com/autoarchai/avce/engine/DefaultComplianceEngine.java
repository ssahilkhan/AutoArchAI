package com.autoarchai.avce.engine;

import com.autoarchai.avce.config.ValidationEngineProperties;
import com.autoarchai.avce.dto.ComplianceEvaluationMetrics;
import com.autoarchai.avce.dto.ComplianceFindingDto;
import com.autoarchai.avce.dto.ComplianceScoreDto;
import com.autoarchai.avce.entity.CompliancePrinciple;
import com.autoarchai.avce.entity.FindingSeverity;
import com.autoarchai.avce.entity.RuleCategory;
import com.autoarchai.avce.knowledge.ComplianceRule;
import com.autoarchai.avce.knowledge.ValidationKnowledgeBase;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import com.autoarchai.model.entity.ElementType;
import com.autoarchai.model.entity.RelationshipType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component("avceComplianceEngine")
@RequiredArgsConstructor
@Slf4j
public class DefaultComplianceEngine implements ComplianceEngine {

    private final ValidationKnowledgeBase knowledgeBase;
    private final ValidationEngineProperties properties;

    @Override
    public List<ComplianceScoreDto> evaluateCompliance(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        long startTime = System.currentTimeMillis();
        List<ComplianceScoreDto> scores = new ArrayList<>();
        for (CompliancePrinciple principle : CompliancePrinciple.values()) {
            scores.add(evaluatePrinciple(principle, elements, relationships));
        }
        long totalElapsed = System.currentTimeMillis() - startTime;
        log.debug("Full compliance evaluation completed in {}ms", totalElapsed);
        return scores;
    }

    @Override
    public ComplianceScoreDto evaluatePrinciple(CompliancePrinciple principle, List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        if (elements == null) elements = List.of();
        if (relationships == null) relationships = List.of();

        long principleStart = System.currentTimeMillis();

        Map<UUID, ArchitectureElement> elementMap = new HashMap<>();
        for (ArchitectureElement element : elements) {
            elementMap.put(element.getId(), element);
        }

        List<ComplianceRule> rules = knowledgeBase.getComplianceRulesByPrinciple(principle);
        List<ComplianceFindingDto> findings = new ArrayList<>();

        switch (principle) {
            case SINGLE_RESPONSIBILITY -> evaluateSingleResponsibility(elements, findings);
            case OPEN_CLOSED -> evaluateOpenClosed(elements, relationships, findings);
            case DEPENDENCY_INVERSION -> evaluateDependencyInversion(elements, relationships, findings);
            case INTERFACE_SEGREGATION -> evaluateInterfaceSegregation(elements, relationships, findings);
            case LISKOV_SUBSTITUTION -> evaluateLiskovSubstitution(elements, elementMap, relationships, findings);
            case DRY -> evaluateDRY(elements, findings);
            case KISS -> evaluateKISS(elements, relationships, findings);
            case SEPARATION_OF_CONCERNS -> evaluateSeparationOfConcerns(elements, relationships, findings);
            case CLEAN_ARCHITECTURE -> evaluateCleanArchitecture(elements, findings);
            case SOLID -> evaluateSOLID(elements, relationships, elementMap, findings);
        }

        for (ComplianceRule rule : rules) {
            boolean rulePassed = findings.stream().noneMatch(f -> f.ruleId().equals(rule.getRuleId()));
            if (!rulePassed) {
                boolean alreadyReported = findings.stream().anyMatch(f -> f.ruleId().equals(rule.getRuleId()));
                if (!alreadyReported) {
                    findings.add(buildFinding(rule.getRuleId(), rule.getSeverity(),
                            "Rule " + rule.getRuleId() + " passed evaluation",
                            List.of(), rule.getRecommendedFix(), 1.0, 0L));
                }
            }
        }

        long principleElapsed = System.currentTimeMillis() - principleStart;
        int total = findings.isEmpty() ? rules.size() : Math.max(findings.size(), rules.size());
        int failed = (int) findings.stream().filter(f -> f.severity() != FindingSeverity.INFO).count();
        int passed = total - failed;
        double score = total == 0 ? 100.0 : (passed * 100.0) / total;
        String detailText = findings.isEmpty() ? "All checks passed." : findings.size() + " finding(s) detected.";

        ComplianceEvaluationMetrics metrics = ComplianceEvaluationMetrics.builder()
                .rulesEvaluated(total)
                .rulesPassed(passed)
                .rulesFailed(failed)
                .criticalViolations((int) findings.stream().filter(f -> f.severity() == FindingSeverity.CRITICAL).count())
                .warnings((int) findings.stream().filter(f -> f.severity() == FindingSeverity.MEDIUM).count())
                .totalExecutionTimeMs(principleElapsed)
                .averageRuleEvaluationTimeMs(total > 0 ? (double) principleElapsed / total : 0.0)
                .validationCoverage(total > 0 ? (passed * 100.0) / total : 100.0)
                .build();

        log.debug("Compliance evaluation for {}: {}/{} rules passed, score={}, findings={}, {}ms",
                principle, passed, total, score, findings.size(), principleElapsed);

        return ComplianceScoreDto.builder()
                .principle(principle)
                .score(score)
                .maxScore(100.0)
                .totalRules(total)
                .passedRules(passed)
                .failedRules(failed)
                .details(detailText)
                .findings(findings)
                .metrics(metrics)
                .build();
    }

    private void evaluateSingleResponsibility(List<ArchitectureElement> elements, List<ComplianceFindingDto> findings) {
        if (elements.isEmpty()) return;

        Map<ElementType, Long> typeCounts = elements.stream()
                .collect(Collectors.groupingBy(ArchitectureElement::getElementType, Collectors.counting()));

        int totalElements = elements.size();
        double threshold = totalElements * (properties.getComplianceThresholds().getSrpTypeDominancePercentage() / 100.0);

        for (Map.Entry<ElementType, Long> entry : typeCounts.entrySet()) {
            if (entry.getValue() > threshold) {
                double actualPercentage = entry.getValue() * 100.0 / totalElements;
                findings.add(buildFinding("SRP-001", FindingSeverity.HIGH,
                        "Element type " + entry.getKey() + " appears " + entry.getValue()
                                + " times (" + String.format("%.1f", actualPercentage)
                                + "%) exceeding " + properties.getComplianceThresholds().getSrpTypeDominancePercentage()
                                + "% threshold of " + totalElements + " total elements",
                        List.of(entry.getKey().name()),
                        "Split components of type " + entry.getKey() + " into more focused responsibilities",
                        0.9, 0L));
            }
        }
    }

    private void evaluateOpenClosed(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships, List<ComplianceFindingDto> findings) {
        long implementsCount = relationships.stream()
                .filter(r -> r.getRelationshipType() == RelationshipType.IMPLEMENTS)
                .count();

        if (implementsCount == 0 && !elements.isEmpty()) {
            findings.add(buildFinding("OCP-001", FindingSeverity.MEDIUM,
                    "No IMPLEMENTS relationships found; extension via abstraction is not used",
                    elements.stream().map(ArchitectureElement::getName).limit(5).collect(Collectors.toList()),
                    "Introduce interfaces and use IMPLEMENTS relationships for extension via abstraction",
                    0.85, 0L));
        }

        Map<ElementType, List<ArchitectureRelationship>> dependsByType = new HashMap<>();
        for (ArchitectureRelationship rel : relationships) {
            if (rel.getRelationshipType() == RelationshipType.DEPENDS_ON) {
                dependsByType.computeIfAbsent(getElementType(elements, rel.getSourceElementId()), k -> new ArrayList<>()).add(rel);
            }
        }

        for (Map.Entry<ElementType, List<ArchitectureRelationship>> entry : dependsByType.entrySet()) {
            if (entry.getKey() == ElementType.DATABASE || entry.getKey() == ElementType.EXTERNAL_SYSTEM) continue;
            long sameTypeDeps = entry.getValue().stream()
                    .filter(rel -> getElementType(elements, rel.getTargetElementId()) == entry.getKey())
                    .count();
            if (sameTypeDeps > 0) {
                List<String> affected = entry.getValue().stream()
                        .filter(rel -> getElementType(elements, rel.getTargetElementId()) == entry.getKey())
                        .map(rel -> getElementName(elements, rel.getSourceElementId()))
                        .distinct().limit(5).collect(Collectors.toList());
                findings.add(buildFinding("OCP-002", FindingSeverity.MEDIUM,
                        entry.getKey() + " elements have " + sameTypeDeps
                                + " DEPENDS_ON relationship(s) to other " + entry.getKey()
                                + " elements, indicating modification rather than extension",
                        affected,
                        "Introduce abstractions to enable extension instead of direct modification of " + entry.getKey() + " elements",
                        0.85, 0L));
            }
        }
    }

    private void evaluateDependencyInversion(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships, List<ComplianceFindingDto> findings) {
        Set<ElementType> highLevelTypes = Set.of(ElementType.SERVICE, ElementType.CONTROLLER);
        Set<ElementType> lowLevelTypes = Set.of(ElementType.REPOSITORY, ElementType.DATABASE);

        for (ArchitectureRelationship rel : relationships) {
            if (rel.getRelationshipType() != RelationshipType.DEPENDS_ON && rel.getRelationshipType() != RelationshipType.CALLS) {
                continue;
            }

            ElementType sourceType = getElementType(elements, rel.getSourceElementId());
            ElementType targetType = getElementType(elements, rel.getTargetElementId());

            if (highLevelTypes.contains(sourceType) && lowLevelTypes.contains(targetType)) {
                String sourceName = getElementName(elements, rel.getSourceElementId());
                String targetName = getElementName(elements, rel.getTargetElementId());
                findings.add(buildFinding("DIP-001", FindingSeverity.HIGH,
                        sourceType + " element '" + sourceName + "' directly depends on " + targetType
                                + " element '" + targetName + "' (ID: " + rel.getTargetElementId() + ")",
                        List.of(sourceName, targetName),
                        "Introduce an interface between " + sourceType + " and " + targetType + " to invert the dependency",
                        1.0, 0L));
            }
        }
    }

    private void evaluateInterfaceSegregation(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships, List<ComplianceFindingDto> findings) {
        Map<UUID, Long> incomingDeps = relationships.stream()
                .filter(r -> r.getRelationshipType() == RelationshipType.DEPENDS_ON)
                .collect(Collectors.groupingBy(ArchitectureRelationship::getTargetElementId, Collectors.counting()));

        Set<UUID> interfaceIds = elements.stream()
                .filter(e -> e.getElementType() == ElementType.INTERFACE)
                .map(ArchitectureElement::getId)
                .collect(Collectors.toSet());

        int maxIncoming = properties.getComplianceThresholds().getIspMaxIncomingWithoutInterface();

        for (Map.Entry<UUID, Long> entry : incomingDeps.entrySet()) {
            if (entry.getValue() > maxIncoming && !interfaceIds.contains(entry.getKey())) {
                String elementName = getElementName(elements, entry.getKey());
                ElementType elementType = getElementType(elements, entry.getKey());
                findings.add(buildFinding("ISP-001", FindingSeverity.MEDIUM,
                        "Element '" + elementName + "' (" + elementType + ") has " + entry.getValue()
                                + " incoming DEPENDS_ON relationships but no INTERFACE element is defined for it (threshold: " + maxIncoming + ")",
                        List.of(elementName),
                        "Define an interface (port) for '" + elementName + "' to formalize its contract and reduce coupling",
                        0.9, 0L));
            }
        }
    }

    private void evaluateLiskovSubstitution(List<ArchitectureElement> elements, Map<UUID, ArchitectureElement> elementMap, List<ArchitectureRelationship> relationships, List<ComplianceFindingDto> findings) {
        for (ArchitectureRelationship rel : relationships) {
            if (rel.getRelationshipType() == RelationshipType.IMPLEMENTS) {
                ArchitectureElement source = elementMap.get(rel.getSourceElementId());
                ArchitectureElement target = elementMap.get(rel.getTargetElementId());

                if (source != null && target != null) {
                    if (source.getId().equals(target.getId())) {
                        findings.add(buildFinding("LSP-001", FindingSeverity.HIGH,
                                "Element '" + source.getName() + "' implements itself, which is not a valid substitution relationship",
                                List.of(source.getName()),
                                "Ensure implementations connect to a distinct interface or base type, not to themselves",
                                1.0, 0L));
                    }
                }
            }
        }
    }

    private void evaluateDRY(List<ArchitectureElement> elements, List<ComplianceFindingDto> findings) {
        Map<String, List<ArchitectureElement>> nameGroups = elements.stream()
                .collect(Collectors.groupingBy(e -> e.getName().toLowerCase(Locale.ROOT)));

        for (Map.Entry<String, List<ArchitectureElement>> entry : nameGroups.entrySet()) {
            if (entry.getValue().size() > 1) {
                String names = entry.getValue().stream()
                        .map(e -> e.getName() + " (" + e.getElementType() + ")")
                        .collect(Collectors.joining(", "));
                List<String> affected = entry.getValue().stream()
                        .map(ArchitectureElement::getName).collect(Collectors.toList());
                findings.add(buildFinding("DRY-001", FindingSeverity.MEDIUM,
                        "Duplicate element names found: " + names,
                        affected,
                        "Rename or merge duplicate elements to ensure a single, unambiguous representation",
                        1.0, 0L));
            }
        }
    }

    private void evaluateKISS(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships, List<ComplianceFindingDto> findings) {
        Map<UUID, Long> outgoingCounts = new HashMap<>();
        for (ArchitectureRelationship rel : relationships) {
            if (rel.getRelationshipType() == RelationshipType.DEPENDS_ON || rel.getRelationshipType() == RelationshipType.CALLS) {
                outgoingCounts.merge(rel.getSourceElementId(), 1L, Long::sum);
            }
        }

        int maxDeps = properties.getComplianceThresholds().getKissMaxOutgoingDependencies();

        for (Map.Entry<UUID, Long> entry : outgoingCounts.entrySet()) {
            if (entry.getValue() > maxDeps) {
                String elementName = getElementName(elements, entry.getKey());
                findings.add(buildFinding("KISS-001", FindingSeverity.MEDIUM,
                        "Element '" + elementName + "' has " + entry.getValue()
                                + " outgoing DEPENDS_ON/CALLS relationships, exceeding the maximum of " + maxDeps,
                        List.of(elementName),
                        "Reduce dependencies through abstraction, facade pattern, or event-driven communication",
                        0.9, 0L));
            }
        }
    }

    private void evaluateSeparationOfConcerns(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships, List<ComplianceFindingDto> findings) {
        Map<UUID, Set<ElementType>> connectedTypes = new HashMap<>();
        for (ArchitectureRelationship rel : relationships) {
            if (rel.getRelationshipType() == RelationshipType.DEPENDS_ON || rel.getRelationshipType() == RelationshipType.CALLS) {
                connectedTypes.computeIfAbsent(rel.getSourceElementId(), k -> new HashSet<>())
                        .add(getElementType(elements, rel.getTargetElementId()));
            }
        }

        int maxTypes = properties.getComplianceThresholds().getSocMaxConnectedTypes();

        for (Map.Entry<UUID, Set<ElementType>> entry : connectedTypes.entrySet()) {
            if (entry.getValue().size() > maxTypes) {
                String elementName = getElementName(elements, entry.getKey());
                findings.add(buildFinding("SOC-001", FindingSeverity.MEDIUM,
                        "Element '" + elementName + "' connects to " + entry.getValue().size()
                                + " different element types, indicating mixed concerns: " + entry.getValue(),
                        List.of(elementName),
                        "Split '" + elementName + "' so each part addresses a single concern",
                        0.85, 0L));
            }
        }
    }

    private void evaluateCleanArchitecture(List<ArchitectureElement> elements, List<ComplianceFindingDto> findings) {
        Set<ElementType> entityTypes = Set.of(ElementType.ENTITY, ElementType.VALUE_OBJECT, ElementType.AGGREGATE);
        Set<ElementType> useCaseTypes = Set.of(ElementType.SERVICE, ElementType.COMPONENT);
        Set<ElementType> adapterTypes = Set.of(ElementType.CONTROLLER, ElementType.REPOSITORY, ElementType.API);
        Set<ElementType> frameworkTypes = Set.of(ElementType.DATABASE, ElementType.EXTERNAL_SYSTEM, ElementType.MESSAGE_QUEUE, ElementType.CACHE);

        boolean hasEntities = elements.stream().anyMatch(e -> entityTypes.contains(e.getElementType()));
        boolean hasUseCases = elements.stream().anyMatch(e -> useCaseTypes.contains(e.getElementType()));
        boolean hasAdapters = elements.stream().anyMatch(e -> adapterTypes.contains(e.getElementType()));
        boolean hasFrameworks = elements.stream().anyMatch(e -> frameworkTypes.contains(e.getElementType()));

        List<String> missingLayers = new ArrayList<>();
        if (!hasEntities) missingLayers.add("entities");
        if (!hasUseCases) missingLayers.add("use cases/services");
        if (!hasAdapters) missingLayers.add("adapters");
        if (!hasFrameworks) missingLayers.add("frameworks");

        if (!missingLayers.isEmpty()) {
            findings.add(buildFinding("CA-001", FindingSeverity.HIGH,
                    "Missing Clean Architecture layers: " + String.join(", ", missingLayers),
                    missingLayers,
                    "Add architecture elements for the missing layers: " + String.join(", ", missingLayers),
                    1.0, 0L));
        }
    }

    private void evaluateSOLID(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships,
                               Map<UUID, ArchitectureElement> elementMap, List<ComplianceFindingDto> findings) {
        evaluateSingleResponsibility(elements, findings);
        evaluateOpenClosed(elements, relationships, findings);
        evaluateDependencyInversion(elements, relationships, findings);
        evaluateInterfaceSegregation(elements, relationships, findings);
        evaluateLiskovSubstitution(elements, elementMap, relationships, findings);
    }

    private ComplianceFindingDto buildFinding(String ruleId, FindingSeverity severity, String evidence,
                                               List<String> affectedComponents, String recommendation,
                                               double confidence, long executionTimeMs) {
        RuleCategory category = lookupRuleCategory(ruleId);
        return ComplianceFindingDto.builder()
                .ruleId(ruleId)
                .severity(severity)
                .ruleCategory(category)
                .evidence(evidence)
                .affectedComponents(affectedComponents)
                .recommendation(recommendation)
                .confidence(confidence)
                .executionTimeMs(executionTimeMs)
                .build();
    }

    private RuleCategory lookupRuleCategory(String ruleId) {
        Optional<ComplianceRule> rule = knowledgeBase.getComplianceRules().stream()
                .filter(r -> r.getRuleId().equals(ruleId))
                .findFirst();
        return rule.map(ComplianceRule::getRuleCategory).orElse(RuleCategory.COMPLIANCE);
    }

    private ElementType getElementType(List<ArchitectureElement> elements, UUID elementId) {
        return elements.stream()
                .filter(e -> e.getId().equals(elementId))
                .map(ArchitectureElement::getElementType)
                .findFirst()
                .orElse(null);
    }

    private String getElementName(List<ArchitectureElement> elements, UUID elementId) {
        return elements.stream()
                .filter(e -> e.getId().equals(elementId))
                .map(ArchitectureElement::getName)
                .findFirst()
                .orElse("Unknown");
    }
}
