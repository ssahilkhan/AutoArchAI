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
import java.util.*;
import java.util.stream.Collectors;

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
    private final ValidationRunRepository validationRunRepository;
    private final AvceMetrics avceMetrics;
    private final ObjectMapper objectMapper;

    @Override
    public ValidationReportDto validate(UUID projectId, UUID modelId) {
        long startTime = System.currentTimeMillis();
        log.info("Starting validation for project={}, model={}", projectId, modelId);

        ValidationRun validationRun = validationRunRepository.save(ValidationRun.builder()
                .projectId(projectId)
                .modelId(modelId)
                .validationEngineVersion("8.0.0")
                .status(ValidationRunStatus.RUNNING)
                .build());

        try {
            ArchitectureModel model = modelRepository.findById(modelId)
                    .orElseThrow(() -> new ValidationEngineException("AVCE", "Architecture model not found: " + modelId));

            List<ArchitectureElement> elements = elementRepository.findByModelId(modelId);
            List<ArchitectureRelationship> relationships = relationshipRepository.findByModelId(modelId);
            List<ArchitectureDecision> decisions = decisionRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
            List<TechnologyRecommendation> recommendations = recommendationRepository.findByProjectIdOrderByCreatedAtDesc(projectId);

            if (elements.isEmpty()) {
                log.warn("No elements found for model {}", modelId);
            }

            ValidationReportDto report = validateModel(model, elements, relationships);

            long elapsed = System.currentTimeMillis() - startTime;

            ValidationReportDto enrichedReport = ValidationReportDto.builder()
                    .id(report.id())
                    .validationRunId(validationRun.getId())
                    .projectId(report.projectId())
                    .modelId(report.modelId())
                    .validationEngineVersion(report.validationEngineVersion())
                    .architectureVersion(report.architectureVersion())
                    .recommendationVersion(report.recommendationVersion())
                    .createdAt(report.createdAt())
                    .totalFindings(report.totalFindings())
                    .criticalCount(report.criticalCount())
                    .highCount(report.highCount())
                    .mediumCount(report.mediumCount())
                    .lowCount(report.lowCount())
                    .infoCount(report.infoCount())
                    .overallComplianceScore(report.overallComplianceScore())
                    .riskScore(report.riskScore())
                    .coverageScore(report.coverageScore())
                    .isValid(report.isValid())
                    .executionTimeMs(elapsed)
                    .totalRulesEvaluated(report.totalRulesEvaluated())
                    .totalRulesPassed(report.totalRulesPassed())
                    .totalRulesFailed(report.totalRulesFailed())
                    .smellCount(report.smellCount())
                    .technologyCheckCount(report.technologyCheckCount())
                    .findings(report.findings())
                    .complianceScores(report.complianceScores())
                    .smells(report.smells())
                    .risks(report.risks())
                    .coverage(report.coverage())
                    .technologyChecks(report.technologyChecks())
                    .build();

            validationRun.setExecutionTimeMs(elapsed);
            validationRun.setFindingCount(report.totalFindings());
            validationRun.setTotalRulesEvaluated(report.totalRulesEvaluated());
            validationRun.setReportId(report.id());
            validationRun.setStatus(ValidationRunStatus.COMPLETED);

            long totalExecTime = report.complianceScores().stream()
                    .filter(s -> s.metrics() != null)
                    .mapToLong(s -> s.metrics().totalExecutionTimeMs())
                    .sum();
            long principleCount = report.complianceScores().stream()
                    .filter(s -> s.metrics() != null)
                    .count();
            validationRun.setAvgRuleEvalTimeMs(principleCount > 0 ? (double) totalExecTime / principleCount : 0.0);
            validationRun.setMaxRuleEvalTimeMs(report.complianceScores().stream()
                    .filter(s -> s.metrics() != null)
                    .mapToLong(s -> s.metrics().totalExecutionTimeMs())
                    .max().orElse(0L));

            validationRunRepository.save(validationRun);

            return enrichedReport;
        } catch (ValidationEngineException e) {
            validationRun.setStatus(ValidationRunStatus.FAILED);
            validationRun.setErrorMessage(e.getMessage());
            validationRun.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            validationRunRepository.save(validationRun);
            throw e;
        } catch (Exception e) {
            validationRun.setStatus(ValidationRunStatus.FAILED);
            validationRun.setErrorMessage(e.getMessage());
            validationRun.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            validationRunRepository.save(validationRun);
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
        UUID projectId = model.getProjectId();

        List<ArchitectureDecision> decisions = decisionRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        List<TechnologyRecommendation> recommendations = recommendationRepository.findByProjectIdOrderByCreatedAtDesc(projectId);

        Map<UUID, ArchitectureElement> elementMap = new HashMap<>();
        for (ArchitectureElement element : elements) {
            elementMap.put(element.getId(), element);
        }

        List<ValidationFindingDto> findings = new ArrayList<>();
        findings.addAll(detectFindingSmells(elements, relationships));
        findings.addAll(detectRuleBasedFindings(elements, relationships));

        List<ComplianceScoreDto> complianceScores = complianceEngine.evaluateCompliance(elements, relationships);
        for (ComplianceScoreDto score : complianceScores) {
            if (score.findings() != null) {
                for (ComplianceFindingDto cf : score.findings()) {
                    findings.add(convertComplianceFinding(cf, elementMap, decisions, recommendations, projectId));
                }
            }
        }

        List<ArchitectureSmellDto> smells = smellDetector.detectSmells(elements, relationships);
        List<RiskAssessmentDto> risks = riskAssessor.assessRisks(elements, relationships);

        List<String> requirementIds = extractRequirementIds(elements, decisions);
        List<RequirementCoverageDto> coverage = coverageAnalyzer.analyzeCoverage(
                elements, relationships, decisions, recommendations, requirementIds);

        List<String> technologyNames = recommendations.stream()
                .map(TechnologyRecommendation::getTechnologyName)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        for (ValidationFindingDto finding : findings) {
            if (finding.requirementIds() == null || finding.requirementIds().isEmpty()) {
                List<String> enrichedReqIds = enrichRequirementIds(finding, elements, elementMap);
                findings.set(findings.indexOf(finding), enrichFinding(finding, enrichedReqIds, List.of(), technologyNames));
            }
        }

        int criticalCount = (int) findings.stream().filter(f -> f.severity() == FindingSeverity.CRITICAL).count();
        int highCount = (int) findings.stream().filter(f -> f.severity() == FindingSeverity.HIGH).count();
        int mediumCount = (int) findings.stream().filter(f -> f.severity() == FindingSeverity.MEDIUM).count();
        int lowCount = (int) findings.stream().filter(f -> f.severity() == FindingSeverity.LOW).count();
        int infoCount = (int) findings.stream().filter(f -> f.severity() == FindingSeverity.INFO).count();

        double overallCompliance = complianceScores.stream()
                .mapToDouble(ComplianceScoreDto::score)
                .average().orElse(100.0);

        double avgRisk = risks.stream()
                .mapToDouble(RiskAssessmentDto::riskScore)
                .average().orElse(0.0);

        long coveredCount = coverage.stream().filter(RequirementCoverageDto::isCovered).count();
        double coverageScore = coverage.isEmpty() ? 100.0 : (coveredCount * 100.0 / coverage.size());

        boolean isValid = criticalCount == 0 && highCount == 0;

        int totalRulesEvaluated = complianceScores.stream()
                .mapToInt(s -> s.totalRules() != null ? s.totalRules() : 0).sum();
        int totalRulesPassed = complianceScores.stream()
                .mapToInt(s -> s.passedRules() != null ? s.passedRules() : 0).sum();
        int totalRulesFailed = complianceScores.stream()
                .mapToInt(s -> s.failedRules() != null ? s.failedRules() : 0).sum();

        List<TechnologyCompatibilityDto> techChecks = technologyValidator.validateTechnologies(recommendations);

        ValidationReportDto report = ValidationReportDto.builder()
                .id(reportId)
                .validationRunId(null)
                .projectId(model.getProjectId())
                .modelId(model.getId())
                .validationEngineVersion("8.0.0")
                .architectureVersion(model.getVersion() != null ? String.valueOf(model.getVersion()) : "1.0.0")
                .recommendationVersion(recommendations.isEmpty() ? null : "1.0.0")
                .totalFindings(findings.size())
                .criticalCount(criticalCount)
                .highCount(highCount)
                .mediumCount(mediumCount)
                .lowCount(lowCount)
                .infoCount(infoCount)
                .overallComplianceScore(Math.round(overallCompliance * 100.0) / 100.0)
                .riskScore(Math.round(avgRisk * 100.0) / 100.0)
                .coverageScore(Math.round(coverageScore * 100.0) / 100.0)
                .isValid(isValid)
                .executionTimeMs(0L)
                .totalRulesEvaluated(totalRulesEvaluated)
                .totalRulesPassed(totalRulesPassed)
                .totalRulesFailed(totalRulesFailed)
                .smellCount(smells.size())
                .technologyCheckCount(techChecks.size())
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

    private ValidationFindingDto convertComplianceFinding(ComplianceFindingDto cf,
                                                           Map<UUID, ArchitectureElement> elementMap,
                                                           List<ArchitectureDecision> decisions,
                                                           List<TechnologyRecommendation> recommendations,
                                                           UUID projectId) {
        List<UUID> elementIds = cf.affectedComponents() != null
                ? cf.affectedComponents().stream()
                    .map(name -> elementMap.values().stream()
                            .filter(e -> e.getName().equals(name))
                            .map(ArchitectureElement::getId)
                            .findFirst().orElse(null))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList())
                : List.of();

        List<String> decisionIds = decisions.stream()
                .map(ArchitectureDecision::getId)
                .map(String::valueOf)
                .collect(Collectors.toList());

        List<String> techRecIds = recommendations.stream()
                .map(TechnologyRecommendation::getTechnologyName)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return ValidationFindingDto.builder()
                .findingId("FIND-" + UUID.randomUUID().toString().substring(0, 8))
                .severity(cf.severity())
                .category(ValidationCategory.COMPLIANCE_VIOLATION)
                .ruleCategory(cf.ruleCategory())
                .ruleId(cf.ruleId())
                .description(cf.evidence())
                .affectedComponents(cf.affectedComponents())
                .evidence(cf.evidence())
                .recommendedFix(cf.recommendation())
                .confidence(cf.confidence())
                .elementIds(elementIds)
                .requirementIds(cf.requirementIds())
                .decisionIds(cf.decisionIds())
                .technologyRecommendationIds(cf.technologyRecommendationIds())
                .build();
    }

    private List<String> enrichRequirementIds(ValidationFindingDto finding,
                                               List<ArchitectureElement> elements,
                                               Map<UUID, ArchitectureElement> elementMap) {
        Set<String> reqIds = new TreeSet<>();

        if (finding.elementId() != null) {
            ArchitectureElement element = elementMap.get(finding.elementId());
            if (element != null && element.getSourceRequirementId() != null && !element.getSourceRequirementId().isBlank()) {
                for (String id : element.getSourceRequirementId().split(",")) {
                    String trimmed = id.trim();
                    if (!trimmed.isEmpty()) reqIds.add(trimmed);
                }
            }
        }

        if (finding.affectedComponents() != null) {
            for (String name : finding.affectedComponents()) {
                elements.stream()
                        .filter(e -> e.getName().equals(name))
                        .filter(e -> e.getSourceRequirementId() != null)
                        .forEach(e -> {
                            for (String id : e.getSourceRequirementId().split(",")) {
                                String trimmed = id.trim();
                                if (!trimmed.isEmpty()) reqIds.add(trimmed);
                            }
                        });
            }
        }

        return new ArrayList<>(reqIds);
    }

    private ValidationFindingDto enrichFinding(ValidationFindingDto finding,
                                                List<String> requirementIds,
                                                List<String> decisionIds,
                                                List<String> technologyRecommendationIds) {
        return ValidationFindingDto.builder()
                .findingId(finding.findingId())
                .severity(finding.severity())
                .category(finding.category())
                .ruleCategory(finding.ruleCategory())
                .ruleId(finding.ruleId())
                .description(finding.description())
                .affectedComponents(finding.affectedComponents())
                .evidence(finding.evidence())
                .recommendedFix(finding.recommendedFix())
                .confidence(finding.confidence())
                .elementId(finding.elementId())
                .relationshipId(finding.relationshipId())
                .requirementIds(requirementIds)
                .decisionIds(decisionIds.isEmpty() ? finding.decisionIds() : decisionIds)
                .elementIds(finding.elementIds())
                .technologyRecommendationIds(technologyRecommendationIds.isEmpty() ? finding.technologyRecommendationIds() : technologyRecommendationIds)
                .build();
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
                        .severity(FindingSeverity.MEDIUM)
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
                        .severity(FindingSeverity.HIGH)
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
                    .projectId(report.projectId())
                    .modelId(report.modelId())
                    .validationRunId(report.validationRunId())
                    .validationEngineVersion(report.validationEngineVersion() != null ? report.validationEngineVersion() : "8.0.0")
                    .architectureVersion(report.architectureVersion())
                    .recommendationVersion(report.recommendationVersion())
                    .totalFindings(report.totalFindings())
                    .criticalCount(report.criticalCount())
                    .highCount(report.highCount())
                    .mediumCount(report.mediumCount())
                    .lowCount(report.lowCount())
                    .infoCount(report.infoCount())
                    .overallComplianceScore(report.overallComplianceScore())
                    .riskScore(report.riskScore())
                    .coverageScore(report.coverageScore())
                    .isValid(report.isValid())
                    .executionTimeMs(report.executionTimeMs())
                    .reportSnapshot(objectMapper.writeValueAsString(report))
                    .build();
            reportRepository.save(entity);
            UUID savedReportId = entity.getId();

            for (ValidationFindingDto finding : report.findings()) {
                findingRepository.save(ValidationFinding.builder()
                        .reportId(savedReportId)
                        .findingId(finding.findingId())
                        .severity(finding.severity())
                        .category(finding.category())
                        .ruleCategory(finding.ruleCategory())
                        .ruleId(finding.ruleId())
                        .description(finding.description())
                        .affectedComponents(finding.affectedComponents() != null ? String.join(",", finding.affectedComponents()) : null)
                        .evidence(finding.evidence())
                        .recommendedFix(finding.recommendedFix())
                        .confidence(finding.confidence())
                        .elementId(finding.elementId())
                        .relationshipId(finding.relationshipId())
                        .requirementIds(finding.requirementIds() != null ? String.join(",", finding.requirementIds()) : null)
                        .decisionIds(finding.decisionIds() != null ? String.join(",", finding.decisionIds()) : null)
                        .elementIds(finding.elementIds() != null ? finding.elementIds().stream().map(UUID::toString).collect(Collectors.joining(",")) : null)
                        .technologyRecommendationIds(finding.technologyRecommendationIds() != null ? String.join(",", finding.technologyRecommendationIds()) : null)
                        .build());
            }

            for (ComplianceScoreDto score : report.complianceScores()) {
                complianceScoreRepository.save(ComplianceScore.builder()
                        .reportId(savedReportId)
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
                        .reportId(savedReportId)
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
                        .reportId(savedReportId)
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
                        .reportId(savedReportId)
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
                        .reportId(savedReportId)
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
