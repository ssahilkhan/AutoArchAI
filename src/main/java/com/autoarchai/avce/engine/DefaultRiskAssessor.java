package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.RiskAssessmentDto;
import com.autoarchai.avce.entity.FindingSeverity;
import com.autoarchai.avce.entity.RiskCategory;
import com.autoarchai.avce.knowledge.RiskRule;
import com.autoarchai.avce.knowledge.ValidationKnowledgeBase;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import com.autoarchai.model.entity.ElementType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component("avceRiskAssessor")
@RequiredArgsConstructor
@Slf4j
public class DefaultRiskAssessor implements RiskAssessor {

    @Qualifier("avceKnowledgeBase")
    private final ValidationKnowledgeBase knowledgeBase;

    @Override
    public List<RiskAssessmentDto> assessRisks(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        List<RiskAssessmentDto> risks = new ArrayList<>();

        Map<UUID, ArchitectureElement> elementMap = elements.stream()
                .collect(Collectors.toMap(ArchitectureElement::getId, e -> e));

        long serviceCount = elements.stream()
                .filter(e -> e.getElementType() == ElementType.SERVICE)
                .count();

        Map<UUID, Long> dependencyCounts = buildDependencyCounts(relationships);
        double averageDependencies = elements.isEmpty() ? 0.0 :
                dependencyCounts.values().stream()
                        .mapToLong(Long::longValue)
                        .average()
                        .orElse(0.0);

        boolean hasCache = elements.stream()
                .anyMatch(e -> e.getElementType() == ElementType.CACHE);
        boolean hasSecurityBoundary = elements.stream()
                .anyMatch(e -> e.getElementType() == ElementType.SECURITY_BOUNDARY);
        boolean hasInterface = elements.stream()
                .anyMatch(e -> e.getElementType() == ElementType.INTERFACE);
        boolean hasEventOrQueue = elements.stream()
                .anyMatch(e -> e.getElementType() == ElementType.EVENT || e.getElementType() == ElementType.MESSAGE_QUEUE);
        boolean hasBoundedContext = elements.stream()
                .anyMatch(e -> e.getElementType() == ElementType.BOUNDED_CONTEXT);

        if (!hasCache && !elements.isEmpty()) {
            risks.add(buildRiskAssessment(
                    RiskCategory.PERFORMANCE,
                    6.0, 7.0,
                    "No CACHE element found in the architecture. Performance may degrade under load without a caching layer.",
                    "Add a CACHE element for frequently accessed data to improve response times",
                    collectNamesByType(elements, ElementType.CACHE)));
        }

        if (serviceCount <= 1 && elements.size() > 5) {
            risks.add(buildRiskAssessment(
                    RiskCategory.SCALABILITY,
                    7.0, 6.0,
                    "Only " + serviceCount + " SERVICE element(s) found with " + elements.size() + " total elements. Architecture may not scale horizontally.",
                    "Consider extracting modules into independent services for horizontal scalability",
                    collectNamesByType(elements, ElementType.SERVICE)));
        }

        if (!hasSecurityBoundary && !elements.isEmpty()) {
            risks.add(buildRiskAssessment(
                    RiskCategory.SECURITY,
                    9.0, 7.0,
                    "No SECURITY_BOUNDARY element found. Attack surface is undefined and security cannot be validated.",
                    "Define SECURITY_BOUNDARY elements to establish authentication and authorization zones",
                    collectNamesByType(elements, ElementType.SECURITY_BOUNDARY)));
        }

        if (!hasRedundancy(elements) && elements.size() > 1) {
            risks.add(buildRiskAssessment(
                    RiskCategory.AVAILABILITY,
                    7.0, 5.0,
                    "No redundancy detected. All elements are unique types with no failover mechanisms.",
                    "Add redundant instances and health check mechanisms for critical services",
                    elements.stream().map(ArchitectureElement::getName).collect(Collectors.joining(", "))));
        }

        if (averageDependencies > 5 && !elements.isEmpty()) {
            List<String> highDepElements = elements.stream()
                    .filter(e -> dependencyCounts.getOrDefault(e.getId(), 0L) > 5)
                    .map(ArchitectureElement::getName)
                    .toList();
            risks.add(buildRiskAssessment(
                    RiskCategory.MAINTAINABILITY,
                    6.0, 6.0,
                    "Average dependencies per element is " + String.format("%.1f", averageDependencies) + " (>5). High coupling makes maintenance difficult.",
                    "Reduce coupling through abstraction layers and dependency inversion",
                    String.join(", ", highDepElements)));
        }

        if (!hasInterface && !elements.isEmpty()) {
            risks.add(buildRiskAssessment(
                    RiskCategory.TECHNICAL_DEBT,
                    5.0, 5.0,
                    "No INTERFACE elements found. Lack of explicit contracts increases technical debt.",
                    "Define INTERFACE elements to formalize component contracts and reduce coupling",
                    collectNamesByType(elements, ElementType.INTERFACE)));
        }

        if (!hasEventOrQueue && !elements.isEmpty()) {
            risks.add(buildRiskAssessment(
                    RiskCategory.RELIABILITY,
                    5.0, 4.0,
                    "No EVENT or MESSAGE_QUEUE elements found. Synchronous-only communication reduces reliability under failure.",
                    "Add EVENT or MESSAGE_QUEUE elements for asynchronous communication patterns",
                    collectNamesByType(elements, ElementType.EVENT, ElementType.MESSAGE_QUEUE)));
        }

        if (!hasBoundedContext && !elements.isEmpty()) {
            risks.add(buildRiskAssessment(
                    RiskCategory.COMPLIANCE,
                    4.0, 5.0,
                    "No BOUNDED_CONTEXT elements found. Domain boundaries are not explicitly defined.",
                    "Define BOUNDED_CONTEXT elements to establish clear domain boundaries",
                    collectNamesByType(elements, ElementType.BOUNDED_CONTEXT)));
        }

        risks.addAll(evaluateKnowledgeBaseRules(elements, relationships, elementMap));

        log.debug("Assessed {} risks across {} elements and {} relationships",
                risks.size(), elements.size(), relationships.size());
        return risks;
    }

    private List<RiskAssessmentDto> evaluateKnowledgeBaseRules(List<ArchitectureElement> elements,
                                                                List<ArchitectureRelationship> relationships,
                                                                Map<UUID, ArchitectureElement> elementMap) {
        List<RiskAssessmentDto> risks = new ArrayList<>();
        List<RiskRule> rules = knowledgeBase.getRiskRules();

        for (RiskRule rule : rules) {
            boolean conditionMet = evaluateRuleCondition(rule, elements, relationships, elementMap);
            if (conditionMet) {
                double impact = severityToImpact(rule.getSeverity());
                double likelihood = 6.0;
                risks.add(buildRiskAssessment(
                        rule.getCategory(),
                        impact, likelihood,
                        rule.getDescription(),
                        rule.getMitigation(),
                        ""));
            }
        }
        return risks;
    }

    private boolean evaluateRuleCondition(RiskRule rule, List<ArchitectureElement> elements,
                                           List<ArchitectureRelationship> relationships,
                                           Map<UUID, ArchitectureElement> elementMap) {
        switch (rule.getCategory()) {
            case PERFORMANCE:
                return !elements.stream().anyMatch(e -> e.getElementType() == ElementType.CACHE);
            case SCALABILITY:
                long svcCount = elements.stream()
                        .filter(e -> e.getElementType() == ElementType.SERVICE)
                        .count();
                return svcCount <= 1 && elements.size() > 5;
            case SECURITY:
                return !elements.stream().anyMatch(e -> e.getElementType() == ElementType.SECURITY_BOUNDARY);
            case AVAILABILITY:
                return !hasRedundancy(elements) && elements.size() > 1;
            case MAINTAINABILITY:
                Map<UUID, Long> depCounts = buildDependencyCounts(relationships);
                double avg = elements.isEmpty() ? 0.0 :
                        depCounts.values().stream().mapToLong(Long::longValue).average().orElse(0.0);
                return avg > 5;
            case TECHNICAL_DEBT:
                return !elements.stream().anyMatch(e -> e.getElementType() == ElementType.INTERFACE);
            case RELIABILITY:
                return !elements.stream().anyMatch(e ->
                        e.getElementType() == ElementType.EVENT || e.getElementType() == ElementType.MESSAGE_QUEUE);
            case COMPLIANCE:
                return !elements.stream().anyMatch(e -> e.getElementType() == ElementType.BOUNDED_CONTEXT);
            default:
                return false;
        }
    }

    private boolean hasRedundancy(List<ArchitectureElement> elements) {
        Map<ElementType, Long> typeCounts = elements.stream()
                .collect(Collectors.groupingBy(ArchitectureElement::getElementType, Collectors.counting()));
        return typeCounts.values().stream().anyMatch(count -> count > 1);
    }

    private Map<UUID, Long> buildDependencyCounts(List<ArchitectureRelationship> relationships) {
        return relationships.stream()
                .collect(Collectors.groupingBy(
                        ArchitectureRelationship::getSourceElementId,
                        Collectors.counting()));
    }

    private double severityToImpact(FindingSeverity severity) {
        switch (severity) {
            case CRITICAL:
                return 9.0;
            case HIGH:
                return 7.0;
            case MEDIUM:
                return 5.0;
            case LOW:
                return 3.0;
            case INFO:
            default:
                return 2.0;
        }
    }

    private RiskAssessmentDto buildRiskAssessment(RiskCategory category, double impact, double likelihood,
                                                   String description, String mitigation,
                                                   String affectedComponents) {
        double riskScore = impact * likelihood;
        return RiskAssessmentDto.builder()
                .riskCategory(category)
                .riskScore(riskScore)
                .impact(impact)
                .likelihood(likelihood)
                .description(description)
                .mitigation(mitigation)
                .affectedComponents(affectedComponents)
                .build();
    }

    private String collectNamesByType(List<ArchitectureElement> elements, ElementType... types) {
        Set<ElementType> typeSet = Set.of(types);
        return elements.stream()
                .filter(e -> typeSet.contains(e.getElementType()))
                .map(ArchitectureElement::getName)
                .collect(Collectors.joining(", "));
    }
}
