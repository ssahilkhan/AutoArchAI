package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.*;
import com.autoarchai.avce.entity.*;
import com.autoarchai.avce.metrics.AvceMetrics;
import com.autoarchai.avce.repository.*;
import com.autoarchai.avce.exception.ValidationEngineException;
import com.autoarchai.decision.entity.ArchitectureDecision;
import com.autoarchai.decision.repository.ArchitectureDecisionRepository;
import com.autoarchai.itre.entity.TechnologyRecommendation;
import com.autoarchai.itre.repository.TechnologyRecommendationRepository;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureModel;
import com.autoarchai.model.entity.ArchitectureRelationship;
import com.autoarchai.model.repository.ArchitectureElementRepository;
import com.autoarchai.model.repository.ArchitectureModelRepository;
import com.autoarchai.model.repository.ArchitectureRelationshipRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component("avceValidationEngine")
@RequiredArgsConstructor
@Slf4j
public class DefaultValidationEngine implements ValidationEngine {

    private final ArchitectureModelRepository modelRepository;
    private final ArchitectureElementRepository elementRepository;
    private final ArchitectureRelationshipRepository relationshipRepository;
    private final ArchitectureDecisionRepository decisionRepository;
    private final TechnologyRecommendationRepository recommendationRepository;
    private final ComplianceEngine complianceEngine;
    private final SmellDetector smellDetector;
    private final TechnologyValidator technologyValidator;
    private final CoverageAnalyzer coverageAnalyzer;
    private final RiskAssessor riskAssessor;
    private final ValidationReportRepository reportRepository;
    private final ValidationFindingRepository findingRepository;
    private final ComplianceScoreRepository complianceScoreRepository;
    private final ArchitectureSmellRepository smellRepository;
    private final RiskAssessmentRepository riskRepository;
    private final RequirementCoverageRepository coverageRepository;
    private final TechnologyCompatibilityRepository compatibilityRepository;
    private final AvceMetrics avceMetrics;
    private final ObjectMapper objectMapper;

    @Override
    public ValidationReportDto validate(UUID projectId, UUID modelId) {
        long startTime = System.currentTimeMillis();
        log.info("Starting validation for project={}, model={}", projectId, modelId);

        try {
            ArchitectureModel model = modelRepository.findById(modelId)
                    .orElseThrow(() -> new ValidationEngineException("AVCE", "Architecture model not found: " + modelId));

            List<ArchitectureElement> elements = elementRepository.findByModelId(modelId);
            List<ArchitectureRelationship> relationships = relationshipRepository.findByModelId(modelId);

            if (elements.isEmpty()) {
                log.warn("No elements found for model {}", modelId);
            }

            return validateModel(model, elements, relationships);
        } catch (ValidationEngineException e) {
            throw e;
        } catch (Exception e) {
            avceMetrics.recordFailure();
            throw new ValidationEngineException("AVCE", "Validation failed: " + e.getMessage(), e);
        } finally {
            long elapsed = System.currentTimeMillis() - startTime;
            avceMetrics.recordExecution(elapsed);
            log.info("Validation completed in {}ms for project={}, model={}", elapsed, projectId, modelId);
        }
    }

    @Override
    public ValidationReportDto validateModel(ArchitectureModel model, List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        UUID reportId = UUID.randomUUID();

        List<ValidationFindingDto> findings = new ArrayList<>();
        findings.addAll(detectFindingSmells(elements, relationships));
        findings.addAll(detectRuleBasedFindings(elements, relationships));

        List<ComplianceScoreDto> complianceScores = complianceEngine.evaluateCompliance(elements, relationships);
        List<ArchitectureSmellDto> smells = smellDetector.detectSmells(elements, relationships);
        List<RiskAssessmentDto> risks = riskAssessor.assessRisks(elements, relationships);

            List<TechnologyRecommendation> recommendations = recommendationRepository.findByProjectIdOrderByCreatedAtDesc(model.getProjectId());
        List<TechnologyCompatibilityDto> techChecks = technologyValidator.validateTechnologies(recommendations);

            List<ArchitectureDecision> decisions = decisionRepository.findByProjectIdOrderByCreatedAtDesc(model.getProjectId());
        List<String> requirementIds = extractRequirementIds(elements, decisions);
        List<RequirementCoverageDto> coverage = coverageAnalyzer.analyzeCoverage(
                elements, relationships, decisions, recommendations, requirementIds);

        int criticalCount = (int) findings.stream().filter(f -> f.severity() == FindingSeverity.CRITICAL).count();
        int errorCount = (int) findings.stream().filter(f -> f.severity() == FindingSeverity.ERROR).count();
        int warningCount = (int) findings.stream().filter(f -> f.severity() == FindingSeverity.WARNING).count();
        int infoCount = (int) findings.stream().filter(f -> f.severity() == FindingSeverity.INFO).count();

        double overallCompliance = complianceScores.stream()
                .mapToDouble(ComplianceScoreDto::score)
                .average().orElse(100.0);

        double avgRisk = risks.stream()
                .mapToDouble(RiskAssessmentDto::riskScore)
                .average().orElse(0.0);

        long coveredCount = coverage.stream().filter(RequirementCoverageDto::isCovered).count();
        double coverageScore = coverage.isEmpty() ? 100.0 : (coveredCount * 100.0 / coverage.size());

        boolean isValid = criticalCount == 0 && errorCount == 0;

        ValidationReportDto report = ValidationReportDto.builder()
                .id(reportId)
                .projectId(model.getProjectId())
                .modelId(model.getId())
                .totalFindings(findings.size())
                .criticalCount(criticalCount)
                .errorCount(errorCount)
                .warningCount(warningCount)
                .infoCount(infoCount)
                .overallComplianceScore(Math.round(overallCompliance * 100.0) / 100.0)
                .riskScore(Math.round(avgRisk * 100.0) / 100.0)
                .coverageScore(Math.round(coverageScore * 100.0) / 100.0)
                .isValid(isValid)
                .executionTimeMs(0L)
                .findings(findings)
                .complianceScores(complianceScores)
                .smells(smells)
                .risks(risks)
                .coverage(coverage)
                .technologyChecks(techChecks)
                .build();

        persistReport(report, model);

        return report;
    }

    private List<ValidationFindingDto> detectFindingSmells(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        List<ValidationFindingDto> findings = new ArrayList<>();

        for (ArchitectureElement element : elements) {
            long outgoingDeps = relationships.stream()
                    .filter(r -> r.getSourceElementId().equals(element.getId()))
                    .filter(r -> r.getRelationshipType() == com.autoarchai.model.entity.RelationshipType.DEPENDS_ON
                            || r.getRelationshipType() == com.autoarchai.model.entity.RelationshipType.CALLS)
                    .count();

            if (outgoingDeps > 7) {
                findings.add(ValidationFindingDto.builder()
                        .findingId("FIND-" + UUID.randomUUID().toString().substring(0, 8))
                        .severity(FindingSeverity.WARNING)
                        .category(ValidationCategory.ARCHITECTURE_SMELL)
                        .ruleId("VAL-012")
                        .description("High coupling detected in component: " + element.getName())
                        .affectedComponents(List.of(element.getName()))
                        .evidence("Component has " + outgoingDeps + " outgoing dependencies (threshold: 7)")
                        .recommendedFix("Reduce dependencies through abstraction or facade pattern")
                        .confidence(0.9)
                        .elementId(element.getId())
                        .build());
            }
        }

        return findings;
    }

    private List<ValidationFindingDto> detectRuleBasedFindings(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        List<ValidationFindingDto> findings = new ArrayList<>();

        List<ArchitectureElement> controllers = elements.stream()
                .filter(e -> e.getElementType() == com.autoarchai.model.entity.ElementType.CONTROLLER)
                .toList();

        List<ArchitectureElement> repositories = elements.stream()
                .filter(e -> e.getElementType() == com.autoarchai.model.entity.ElementType.REPOSITORY)
                .toList();

        for (ArchitectureElement controller : controllers) {
            boolean accessesRepo = relationships.stream()
                    .filter(r -> r.getSourceElementId().equals(controller.getId()))
                    .anyMatch(r -> {
                        ArchitectureElement target = elements.stream()
                                .filter(e -> e.getId().equals(r.getTargetElementId()))
                                .findFirst().orElse(null);
                        return target != null && target.getElementType() == com.autoarchai.model.entity.ElementType.REPOSITORY;
                    });

            if (accessesRepo) {
                findings.add(ValidationFindingDto.builder()
                        .findingId("FIND-" + UUID.randomUUID().toString().substring(0, 8))
                        .severity(FindingSeverity.ERROR)
                        .category(ValidationCategory.CLEAN_ARCHITECTURE)
                        .ruleId("VAL-003")
                        .description("Controller directly accesses repository: " + controller.getName())
                        .affectedComponents(List.of(controller.getName()))
                        .evidence("Controller has direct DEPENDS_ON or CALLS relationship to a REPOSITORY element")
                        .recommendedFix("Introduce a service layer between controller and repository")
                        .confidence(1.0)
                        .elementId(controller.getId())
                        .build());
            }
        }

        detectCircularDependencies(elements, relationships, findings);

        return findings;
    }

    private void detectCircularDependencies(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships, List<ValidationFindingDto> findings) {
        java.util.Map<UUID, List<UUID>> adjacencyList = new java.util.HashMap<>();
        for (ArchitectureElement element : elements) {
            adjacencyList.put(element.getId(), new ArrayList<>());
        }
        for (ArchitectureRelationship rel : relationships) {
            if (rel.getRelationshipType() == com.autoarchai.model.entity.RelationshipType.DEPENDS_ON
                    || rel.getRelationshipType() == com.autoarchai.model.entity.RelationshipType.CALLS) {
                adjacencyList.computeIfAbsent(rel.getSourceElementId(), k -> new ArrayList<>())
                        .add(rel.getTargetElementId());
            }
        }

        java.util.Set<UUID> visited = new java.util.HashSet<>();
        java.util.Set<UUID> recursionStack = new java.util.HashSet<>();

        for (ArchitectureElement element : elements) {
            if (!visited.contains(element.getId())) {
                detectCycleDFS(element.getId(), adjacencyList, visited, recursionStack, elements, findings);
            }
        }
    }

    private void detectCycleDFS(UUID nodeId, java.util.Map<UUID, List<UUID>> adjacencyList,
                                 java.util.Set<UUID> visited, java.util.Set<UUID> recursionStack,
                                 List<ArchitectureElement> elements, List<ValidationFindingDto> findings) {
        visited.add(nodeId);
        recursionStack.add(nodeId);

        List<UUID> neighbors = adjacencyList.getOrDefault(nodeId, List.of());
        for (UUID neighbor : neighbors) {
            if (!visited.contains(neighbor)) {
                detectCycleDFS(neighbor, adjacencyList, visited, recursionStack, elements, findings);
            } else if (recursionStack.contains(neighbor)) {
                String nodeName = elements.stream()
                        .filter(e -> e.getId().equals(nodeId))
                        .map(ArchitectureElement::getName)
                        .findFirst().orElse("Unknown");
                findings.add(ValidationFindingDto.builder()
                        .findingId("FIND-" + UUID.randomUUID().toString().substring(0, 8))
                        .severity(FindingSeverity.CRITICAL)
                        .category(ValidationCategory.CLEAN_ARCHITECTURE)
                        .ruleId("VAL-002")
                        .description("Circular dependency detected involving: " + nodeName)
                        .affectedComponents(List.of(nodeName))
                        .evidence("Cycle detected in dependency graph")
                        .recommendedFix("Break the cycle using dependency inversion or interface extraction")
                        .confidence(1.0)
                        .elementId(nodeId)
                        .build());
            }
        }

        recursionStack.remove(nodeId);
    }

    private List<String> extractRequirementIds(List<ArchitectureElement> elements, List<ArchitectureDecision> decisions) {
        java.util.Set<String> reqIds = new java.util.TreeSet<>();

        for (ArchitectureElement element : elements) {
            if (element.getSourceRequirementId() != null && !element.getSourceRequirementId().isBlank()) {
                for (String id : element.getSourceRequirementId().split(",")) {
                    String trimmed = id.trim();
                    if (!trimmed.isEmpty()) {
                        reqIds.add(trimmed);
                    }
                }
            }
        }

        for (ArchitectureDecision decision : decisions) {
            if (decision.getSupportingRequirements() != null && !decision.getSupportingRequirements().isBlank()) {
                for (String id : decision.getSupportingRequirements().split(",")) {
                    String trimmed = id.trim();
                    if (!trimmed.isEmpty()) {
                        reqIds.add(trimmed);
                    }
                }
            }
        }

        return new ArrayList<>(reqIds);
    }

    private void persistReport(ValidationReportDto report, ArchitectureModel model) {
        try {
            ValidationReport entity = ValidationReport.builder()
                    .id(report.id())
                    .projectId(report.projectId())
                    .modelId(report.modelId())
                    .totalFindings(report.totalFindings())
                    .criticalCount(report.criticalCount())
                    .errorCount(report.errorCount())
                    .warningCount(report.warningCount())
                    .infoCount(report.infoCount())
                    .overallComplianceScore(report.overallComplianceScore())
                    .riskScore(report.riskScore())
                    .coverageScore(report.coverageScore())
                    .isValid(report.isValid())
                    .executionTimeMs(report.executionTimeMs())
                    .reportSnapshot(objectMapper.writeValueAsString(report))
                    .build();
            reportRepository.save(entity);

            for (ValidationFindingDto finding : report.findings()) {
                findingRepository.save(ValidationFinding.builder()
                        .reportId(report.id())
                        .findingId(finding.findingId())
                        .severity(finding.severity())
                        .category(finding.category())
                        .ruleId(finding.ruleId())
                        .description(finding.description())
                        .affectedComponents(finding.affectedComponents() != null ? String.join(",", finding.affectedComponents()) : null)
                        .evidence(finding.evidence())
                        .recommendedFix(finding.recommendedFix())
                        .confidence(finding.confidence())
                        .elementId(finding.elementId())
                        .relationshipId(finding.relationshipId())
                        .build());
            }

            for (ComplianceScoreDto score : report.complianceScores()) {
                complianceScoreRepository.save(ComplianceScore.builder()
                        .reportId(report.id())
                        .principle(score.principle())
                        .score(score.score())
                        .maxScore(score.maxScore())
                        .totalRules(score.totalRules())
                        .passedRules(score.passedRules())
                        .failedRules(score.failedRules())
                        .details(score.details())
                        .build());
            }

            for (ArchitectureSmellDto smell : report.smells()) {
                smellRepository.save(ArchitectureSmell.builder()
                        .reportId(report.id())
                        .smellType(smell.smellType())
                        .componentName(smell.componentName())
                        .description(smell.description())
                        .severity(smell.severity())
                        .evidence(smell.evidence())
                        .recommendedFix(smell.recommendedFix())
                        .elementId(smell.elementId())
                        .build());
            }

            for (RiskAssessmentDto risk : report.risks()) {
                riskRepository.save(RiskAssessment.builder()
                        .reportId(report.id())
                        .riskCategory(risk.riskCategory())
                        .riskScore(risk.riskScore())
                        .impact(risk.impact())
                        .likelihood(risk.likelihood())
                        .description(risk.description())
                        .mitigation(risk.mitigation())
                        .affectedComponents(risk.affectedComponents())
                        .build());
            }

            for (RequirementCoverageDto cov : report.coverage()) {
                coverageRepository.save(RequirementCoverage.builder()
                        .reportId(report.id())
                        .requirementId(cov.requirementId())
                        .requirementTitle(cov.requirementTitle())
                        .isCovered(cov.isCovered())
                        .coveredByDecisions(cov.coveredByDecisions() != null ? String.join(",", cov.coveredByDecisions()) : null)
                        .coveredByElements(cov.coveredByElements() != null ? String.join(",", cov.coveredByElements()) : null)
                        .coveredByTechnologies(cov.coveredByTechnologies() != null ? String.join(",", cov.coveredByTechnologies()) : null)
                        .coverageGaps(cov.coverageGaps() != null ? String.join(";", cov.coverageGaps()) : null)
                        .build());
            }

            for (TechnologyCompatibilityDto compat : report.technologyChecks()) {
                compatibilityRepository.save(TechnologyCompatibility.builder()
                        .reportId(report.id())
                        .technologyA(compat.technologyA())
                        .technologyB(compat.technologyB())
                        .isCompatible(compat.isCompatible())
                        .compatibilityStatus(compat.compatibilityStatus())
                        .description(compat.description())
                        .recommendation(compat.recommendation())
                        .build());
            }

            log.info("Persisted validation report {} with {} findings", report.id(), report.totalFindings());
        } catch (Exception e) {
            log.error("Failed to persist validation report: {}", e.getMessage(), e);
        }
    }
}
