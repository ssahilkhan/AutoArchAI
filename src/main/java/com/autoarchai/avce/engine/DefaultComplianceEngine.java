package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.ComplianceScoreDto;
import com.autoarchai.avce.entity.CompliancePrinciple;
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

    @Override
    public List<ComplianceScoreDto> evaluateCompliance(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        List<ComplianceScoreDto> scores = new ArrayList<>();
        for (CompliancePrinciple principle : CompliancePrinciple.values()) {
            scores.add(evaluatePrinciple(principle, elements, relationships));
        }
        return scores;
    }

    @Override
    public ComplianceScoreDto evaluatePrinciple(CompliancePrinciple principle, List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        if (elements == null) elements = List.of();
        if (relationships == null) relationships = List.of();

        Map<UUID, ArchitectureElement> elementMap = new HashMap<>();
        for (ArchitectureElement element : elements) {
            elementMap.put(element.getId(), element);
        }

        List<ComplianceRule> rules = knowledgeBase.getComplianceRulesByPrinciple(principle);

        List<String> details = new ArrayList<>();
        int passed = 0;
        int total = 0;

        switch (principle) {
            case SINGLE_RESPONSIBILITY -> {
                List<String> result = evaluateSingleResponsibility(elements);
                passed += result.isEmpty() ? 1 : 0;
                total++;
                details.addAll(result);
            }
            case OPEN_CLOSED -> {
                List<String> result = evaluateOpenClosed(elements, relationships);
                passed += result.isEmpty() ? 1 : 0;
                total++;
                details.addAll(result);
            }
            case DEPENDENCY_INVERSION -> {
                List<String> result = evaluateDependencyInversion(elements, relationships);
                passed += result.isEmpty() ? 1 : 0;
                total++;
                details.addAll(result);
            }
            case INTERFACE_SEGREGATION -> {
                List<String> result = evaluateInterfaceSegregation(elements, relationships);
                passed += result.isEmpty() ? 1 : 0;
                total++;
                details.addAll(result);
            }
            case LISKOV_SUBSTITUTION -> {
                List<String> result = evaluateLiskovSubstitution(elements, elementMap, relationships);
                passed += result.isEmpty() ? 1 : 0;
                total++;
                details.addAll(result);
            }
            case DRY -> {
                List<String> result = evaluateDRY(elements);
                passed += result.isEmpty() ? 1 : 0;
                total++;
                details.addAll(result);
            }
            case KISS -> {
                List<String> result = evaluateKISS(elements, relationships);
                passed += result.isEmpty() ? 1 : 0;
                total++;
                details.addAll(result);
            }
            case SEPARATION_OF_CONCERNS -> {
                List<String> result = evaluateSeparationOfConcerns(elements, relationships);
                passed += result.isEmpty() ? 1 : 0;
                total++;
                details.addAll(result);
            }
            case CLEAN_ARCHITECTURE -> {
                List<String> result = evaluateCleanArchitecture(elements);
                passed += result.isEmpty() ? 1 : 0;
                total++;
                details.addAll(result);
            }
            case SOLID -> {
                List<String> srpDetails = evaluateSingleResponsibility(elements);
                List<String> ocpDetails = evaluateOpenClosed(elements, relationships);
                List<String> dipDetails = evaluateDependencyInversion(elements, relationships);
                List<String> ispDetails = evaluateInterfaceSegregation(elements, relationships);
                List<String> lspDetails = evaluateLiskovSubstitution(elements, elementMap, relationships);

                int solidPassed = 0;
                int solidTotal = 5;
                if (srpDetails.isEmpty()) solidPassed++;
                if (ocpDetails.isEmpty()) solidPassed++;
                if (dipDetails.isEmpty()) solidPassed++;
                if (ispDetails.isEmpty()) solidPassed++;
                if (lspDetails.isEmpty()) solidPassed++;

                passed = solidPassed;
                total = solidTotal;
                if (!srpDetails.isEmpty()) details.addAll(srpDetails);
                if (!ocpDetails.isEmpty()) details.addAll(ocpDetails);
                if (!dipDetails.isEmpty()) details.addAll(dipDetails);
                if (!ispDetails.isEmpty()) details.addAll(ispDetails);
                if (!lspDetails.isEmpty()) details.addAll(lspDetails);
            }
        }

        for (ComplianceRule rule : rules) {
            total++;
            boolean rulePassed = details.stream().noneMatch(d -> d.startsWith("FAIL:" + rule.getRuleId()));
            if (rulePassed) {
                passed++;
            }
        }

        int failed = total - passed;
        double score = total == 0 ? 100.0 : (passed * 100.0) / total;
        String detailText = details.isEmpty() ? "All checks passed." : String.join("; ", details);

        log.debug("Compliance evaluation for {}: {}/{} rules passed, score={}", principle, passed, total, score);

        return ComplianceScoreDto.builder()
                .principle(principle)
                .score(score)
                .maxScore(100.0)
                .totalRules(total)
                .passedRules(passed)
                .failedRules(failed)
                .details(detailText)
                .build();
    }

    private List<String> evaluateSingleResponsibility(List<ArchitectureElement> elements) {
        List<String> failures = new ArrayList<>();
        if (elements.isEmpty()) {
            return failures;
        }

        Map<ElementType, Long> typeCounts = elements.stream()
                .collect(Collectors.groupingBy(ArchitectureElement::getElementType, Collectors.counting()));

        int totalElements = elements.size();
        double threshold = totalElements * 0.4;

        for (Map.Entry<ElementType, Long> entry : typeCounts.entrySet()) {
            if (entry.getValue() > threshold) {
                failures.add("FAIL:SRP - Element type " + entry.getKey() + " appears " + entry.getValue()
                        + " times (" + String.format("%.1f", (entry.getValue() * 100.0 / totalElements))
                        + "%) exceeding 40% threshold of " + totalElements + " total elements");
            }
        }

        return failures;
    }

    private List<String> evaluateOpenClosed(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        List<String> failures = new ArrayList<>();

        long implementsCount = relationships.stream()
                .filter(r -> r.getRelationshipType() == RelationshipType.IMPLEMENTS)
                .count();

        if (implementsCount == 0 && !elements.isEmpty()) {
            failures.add("FAIL:OCP - No IMPLEMENTS relationships found; extension via abstraction is not used");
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
                failures.add("FAIL:OCP - " + entry.getKey() + " elements have " + sameTypeDeps
                        + " DEPENDS_ON relationship(s) to other " + entry.getKey()
                        + " elements, indicating modification rather than extension");
            }
        }

        return failures;
    }

    private List<String> evaluateDependencyInversion(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        List<String> failures = new ArrayList<>();

        Set<ElementType> highLevelTypes = Set.of(ElementType.SERVICE, ElementType.CONTROLLER);
        Set<ElementType> lowLevelTypes = Set.of(ElementType.REPOSITORY, ElementType.DATABASE);

        for (ArchitectureRelationship rel : relationships) {
            if (rel.getRelationshipType() != RelationshipType.DEPENDS_ON && rel.getRelationshipType() != RelationshipType.CALLS) {
                continue;
            }

            ElementType sourceType = getElementType(elements, rel.getSourceElementId());
            ElementType targetType = getElementType(elements, rel.getTargetElementId());

            if (highLevelTypes.contains(sourceType) && lowLevelTypes.contains(targetType)) {
                failures.add("FAIL:DIP - " + sourceType + " element directly depends on " + targetType
                        + " element (ID: " + rel.getTargetElementId() + ")");
            }
        }

        return failures;
    }

    private List<String> evaluateInterfaceSegregation(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        List<String> failures = new ArrayList<>();

        Map<UUID, Long> incomingDeps = relationships.stream()
                .filter(r -> r.getRelationshipType() == RelationshipType.DEPENDS_ON)
                .collect(Collectors.groupingBy(ArchitectureRelationship::getTargetElementId, Collectors.counting()));

        Set<UUID> interfaceIds = elements.stream()
                .filter(e -> e.getElementType() == ElementType.INTERFACE)
                .map(ArchitectureElement::getId)
                .collect(Collectors.toSet());

        for (Map.Entry<UUID, Long> entry : incomingDeps.entrySet()) {
            if (entry.getValue() > 2 && !interfaceIds.contains(entry.getKey())) {
                String elementName = getElementName(elements, entry.getKey());
                failures.add("FAIL:ISP - Element '" + elementName + "' has " + entry.getValue()
                        + " incoming DEPENDS_ON relationships but no INTERFACE element is defined for it");
            }
        }

        return failures;
    }

    private List<String> evaluateLiskovSubstitution(List<ArchitectureElement> elements, Map<UUID, ArchitectureElement> elementMap, List<ArchitectureRelationship> relationships) {
        List<String> failures = new ArrayList<>();

        for (ArchitectureRelationship rel : relationships) {
            if (rel.getRelationshipType() == RelationshipType.IMPLEMENTS) {
                ArchitectureElement source = elementMap.get(rel.getSourceElementId());
                ArchitectureElement target = elementMap.get(rel.getTargetElementId());

                if (source != null && target != null) {
                    if (source.getId().equals(target.getId())) {
                        failures.add("FAIL:LSP - Element '" + source.getName()
                                + "' implements itself, which is not a valid substitution relationship");
                    }
                }
            }
        }

        return failures;
    }

    private List<String> evaluateDRY(List<ArchitectureElement> elements) {
        List<String> failures = new ArrayList<>();

        Map<String, List<ArchitectureElement>> nameGroups = elements.stream()
                .collect(Collectors.groupingBy(e -> e.getName().toLowerCase(Locale.ROOT)));

        for (Map.Entry<String, List<ArchitectureElement>> entry : nameGroups.entrySet()) {
            if (entry.getValue().size() > 1) {
                String names = entry.getValue().stream()
                        .map(e -> e.getName() + " (" + e.getElementType() + ")")
                        .collect(Collectors.joining(", "));
                failures.add("FAIL:DRY - Duplicate element names found: " + names);
            }
        }

        return failures;
    }

    private List<String> evaluateKISS(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        List<String> failures = new ArrayList<>();

        Map<UUID, Long> outgoingCounts = new HashMap<>();
        for (ArchitectureRelationship rel : relationships) {
            if (rel.getRelationshipType() == RelationshipType.DEPENDS_ON || rel.getRelationshipType() == RelationshipType.CALLS) {
                outgoingCounts.merge(rel.getSourceElementId(), 1L, Long::sum);
            }
        }

        for (Map.Entry<UUID, Long> entry : outgoingCounts.entrySet()) {
            if (entry.getValue() > 7) {
                String elementName = getElementName(elements, entry.getKey());
                failures.add("FAIL:KISS - Element '" + elementName + "' has " + entry.getValue()
                        + " outgoing DEPENDS_ON/CALLS relationships, exceeding the maximum of 7");
            }
        }

        return failures;
    }

    private List<String> evaluateSeparationOfConcerns(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        List<String> failures = new ArrayList<>();

        Map<UUID, Set<ElementType>> connectedTypes = new HashMap<>();
        for (ArchitectureRelationship rel : relationships) {
            if (rel.getRelationshipType() == RelationshipType.DEPENDS_ON || rel.getRelationshipType() == RelationshipType.CALLS) {
                connectedTypes.computeIfAbsent(rel.getSourceElementId(), k -> new HashSet<>())
                        .add(getElementType(elements, rel.getTargetElementId()));
            }
        }

        for (Map.Entry<UUID, Set<ElementType>> entry : connectedTypes.entrySet()) {
            if (entry.getValue().size() > 5) {
                String elementName = getElementName(elements, entry.getKey());
                failures.add("FAIL:SOC - Element '" + elementName + "' connects to " + entry.getValue().size()
                        + " different element types, indicating mixed concerns: " + entry.getValue());
            }
        }

        return failures;
    }

    private List<String> evaluateCleanArchitecture(List<ArchitectureElement> elements) {
        List<String> failures = new ArrayList<>();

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
            failures.add("FAIL:CA - Missing Clean Architecture layers: " + String.join(", ", missingLayers));
        }

        return failures;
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
