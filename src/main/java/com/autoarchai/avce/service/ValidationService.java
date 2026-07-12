package com.autoarchai.avce.service;

import com.autoarchai.avce.dto.*;
import com.autoarchai.avce.engine.ValidationEngine;
import com.autoarchai.avce.entity.*;
import com.autoarchai.avce.exception.ReportNotFoundException;
import com.autoarchai.avce.exception.ValidationEngineException;
import com.autoarchai.avce.metrics.AvceMetrics;
import com.autoarchai.avce.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ValidationService {

    private final ValidationEngine validationEngine;
    private final ValidationReportRepository reportRepository;
    private final ValidationFindingRepository findingRepository;
    private final ComplianceScoreRepository complianceScoreRepository;
    private final ArchitectureSmellRepository smellRepository;
    private final RiskAssessmentRepository riskRepository;
    private final RequirementCoverageRepository coverageRepository;
    private final TechnologyCompatibilityRepository compatibilityRepository;
    private final ValidationRunRepository validationRunRepository;
    private final AvceMetrics avceMetrics;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
            .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory())
            .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
            .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public ValidationReportDto validate(UUID projectId, UUID modelId) {
        log.info("Validating project={}, model={}", projectId, modelId);
        ValidationReportDto report = validationEngine.validate(projectId, modelId);
        avceMetrics.recordValidation(report.totalFindings());
        avceMetrics.recordReportGenerated();
        return report;
    }

    public ValidationReportDto getLatestReport(UUID projectId) {
        var entity = reportRepository.findLatestByProjectId(projectId);
        if (entity == null) {
            throw new ReportNotFoundException("No validation report found for project: " + projectId);
        }
        return reconstructReport(entity.getId());
    }

    public List<ValidationReportDto> getReportHistory(UUID projectId) {
        return reportRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(entity -> reconstructReport(entity.getId()))
                .toList();
    }

    public ValidationReportDto getReport(UUID reportId) {
        if (!reportRepository.existsById(reportId)) {
            throw new ReportNotFoundException("Validation report not found: " + reportId);
        }
        return reconstructReport(reportId);
    }

    public List<ValidationRunDto> getRunHistory(UUID projectId) {
        return validationRunRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(this::toRunDto)
                .toList();
    }

    public ValidationRunDto getLatestRun(UUID projectId) {
        ValidationRun run = validationRunRepository.findLatestByProjectId(projectId);
        if (run == null) {
            return null;
        }
        return toRunDto(run);
    }

    public List<ValidationFindingDto> getFindings(UUID reportId) {
        return findingRepository.findByReportIdOrderByCreatedAtDesc(reportId).stream()
                .map(f -> ValidationFindingDto.builder()
                        .findingId(f.getFindingId())
                        .severity(f.getSeverity())
                        .category(f.getCategory())
                        .ruleCategory(f.getRuleCategory())
                        .ruleId(f.getRuleId())
                        .description(f.getDescription())
                        .affectedComponents(f.getAffectedComponents() != null ? List.of(f.getAffectedComponents().split(",")) : List.of())
                        .evidence(f.getEvidence())
                        .recommendedFix(f.getRecommendedFix())
                        .confidence(f.getConfidence())
                        .elementId(f.getElementId())
                        .relationshipId(f.getRelationshipId())
                        .requirementIds(f.getRequirementIds() != null ? List.of(f.getRequirementIds().split(",")) : List.of())
                        .decisionIds(f.getDecisionIds() != null ? List.of(f.getDecisionIds().split(",")) : List.of())
                        .elementIds(f.getElementIds() != null && !f.getElementIds().isBlank() ? java.util.Arrays.stream(f.getElementIds().split(",")).filter(s -> !s.isBlank()).map(UUID::fromString).collect(Collectors.toList()) : List.of())
                        .technologyRecommendationIds(f.getTechnologyRecommendationIds() != null ? List.of(f.getTechnologyRecommendationIds().split(",")) : List.of())
                        .build())
                .toList();
    }

    public List<ComplianceScoreDto> getComplianceScores(UUID reportId) {
        return complianceScoreRepository.findByReportIdOrderByCreatedAtDesc(reportId).stream()
                .map(c -> ComplianceScoreDto.builder()
                        .principle(c.getPrinciple())
                        .score(c.getScore())
                        .maxScore(c.getMaxScore())
                        .totalRules(c.getTotalRules())
                        .passedRules(c.getPassedRules())
                        .failedRules(c.getFailedRules())
                        .details(c.getDetails())
                        .build())
                .toList();
    }

    public List<ArchitectureSmellDto> getSmells(UUID reportId) {
        return smellRepository.findByReportIdOrderByCreatedAtDesc(reportId).stream()
                .map(s -> ArchitectureSmellDto.builder()
                        .smellType(s.getSmellType())
                        .componentName(s.getComponentName())
                        .description(s.getDescription())
                        .severity(s.getSeverity())
                        .evidence(s.getEvidence())
                        .recommendedFix(s.getRecommendedFix())
                        .elementId(s.getElementId())
                        .build())
                .toList();
    }

    public List<RiskAssessmentDto> getRisks(UUID reportId) {
        return riskRepository.findByReportIdOrderByCreatedAtDesc(reportId).stream()
                .map(r -> RiskAssessmentDto.builder()
                        .riskCategory(r.getRiskCategory())
                        .riskScore(r.getRiskScore())
                        .impact(r.getImpact())
                        .likelihood(r.getLikelihood())
                        .description(r.getDescription())
                        .mitigation(r.getMitigation())
                        .affectedComponents(r.getAffectedComponents())
                        .build())
                .toList();
    }

    public List<RequirementCoverageDto> getCoverage(UUID reportId) {
        return coverageRepository.findByReportIdOrderByCreatedAtDesc(reportId).stream()
                .map(c -> RequirementCoverageDto.builder()
                        .requirementId(c.getRequirementId())
                        .requirementTitle(c.getRequirementTitle())
                        .isCovered(c.getIsCovered())
                        .coveredByDecisions(c.getCoveredByDecisions() != null ? List.of(c.getCoveredByDecisions().split(",")) : List.of())
                        .coveredByElements(c.getCoveredByElements() != null ? List.of(c.getCoveredByElements().split(",")) : List.of())
                        .coveredByTechnologies(c.getCoveredByTechnologies() != null ? List.of(c.getCoveredByTechnologies().split(",")) : List.of())
                        .coverageGaps(c.getCoverageGaps() != null ? List.of(c.getCoverageGaps().split(";")) : List.of())
                        .build())
                .toList();
    }

    public List<TechnologyCompatibilityDto> getTechnologyChecks(UUID reportId) {
        return compatibilityRepository.findByReportIdOrderByCreatedAtDesc(reportId).stream()
                .map(t -> TechnologyCompatibilityDto.builder()
                        .technologyA(t.getTechnologyA())
                        .technologyB(t.getTechnologyB())
                        .isCompatible(t.getIsCompatible())
                        .compatibilityStatus(t.getCompatibilityStatus())
                        .description(t.getDescription())
                        .recommendation(t.getRecommendation())
                        .build())
                .toList();
    }

    public String exportReport(UUID reportId, ReportFormat format) {
        ValidationReportDto report = reconstructReport(reportId);
        try {
            return switch (format) {
                case JSON -> objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(report);
                case YAML -> yamlMapper.writerWithDefaultPrettyPrinter().writeValueAsString(report);
                case MARKDOWN -> generateMarkdown(report);
                case HTML -> generateHtml(report);
            };
        } catch (Exception e) {
            throw new ValidationEngineException("AVCE", "Failed to export report: " + e.getMessage(), e);
        }
    }

    private ValidationReportDto reconstructReport(UUID reportId) {
        var reportEntity = reportRepository.findById(reportId)
                .orElseThrow(() -> new ReportNotFoundException("Report not found: " + reportId));

        List<ValidationFindingDto> findings = getFindings(reportId);
        List<ComplianceScoreDto> complianceScores = getComplianceScores(reportId);
        List<ArchitectureSmellDto> smells = getSmells(reportId);
        List<RiskAssessmentDto> risks = getRisks(reportId);
        List<RequirementCoverageDto> coverage = getCoverage(reportId);
        List<TechnologyCompatibilityDto> techChecks = getTechnologyChecks(reportId);

        int totalRulesEvaluated = complianceScores.stream()
                .mapToInt(s -> s.totalRules() != null ? s.totalRules() : 0).sum();
        int totalRulesPassed = complianceScores.stream()
                .mapToInt(s -> s.passedRules() != null ? s.passedRules() : 0).sum();
        int totalRulesFailed = complianceScores.stream()
                .mapToInt(s -> s.failedRules() != null ? s.failedRules() : 0).sum();

        return ValidationReportDto.builder()
                .id(reportEntity.getId())
                .validationRunId(reportEntity.getValidationRunId())
                .projectId(reportEntity.getProjectId())
                .modelId(reportEntity.getModelId())
                .validationEngineVersion(reportEntity.getValidationEngineVersion())
                .architectureVersion(reportEntity.getArchitectureVersion())
                .recommendationVersion(reportEntity.getRecommendationVersion())
                .createdAt(reportEntity.getCreatedAt())
                .totalFindings(reportEntity.getTotalFindings())
                .criticalCount(reportEntity.getCriticalCount())
                .highCount(reportEntity.getHighCount())
                .mediumCount(reportEntity.getMediumCount())
                .lowCount(reportEntity.getLowCount())
                .infoCount(reportEntity.getInfoCount())
                .overallComplianceScore(reportEntity.getOverallComplianceScore())
                .riskScore(reportEntity.getRiskScore())
                .coverageScore(reportEntity.getCoverageScore())
                .isValid(reportEntity.getIsValid())
                .executionTimeMs(reportEntity.getExecutionTimeMs())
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
    }

    private String generateMarkdown(ValidationReportDto report) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Architecture Validation Report\n\n");
        sb.append("## Executive Summary\n\n");
        sb.append("- **Project ID**: ").append(report.projectId()).append("\n");
        sb.append("- **Model ID**: ").append(report.modelId()).append("\n");
        sb.append("- **Valid**: ").append(report.isValid() ? "YES" : "NO").append("\n");
        sb.append("- **Compliance Score**: ").append(report.overallComplianceScore()).append("%\n");
        sb.append("- **Risk Score**: ").append(report.riskScore()).append("\n");
        sb.append("- **Coverage Score**: ").append(report.coverageScore()).append("%\n");
        sb.append("- **Total Findings**: ").append(report.totalFindings()).append("\n");
        sb.append("  - Critical: ").append(report.criticalCount()).append("\n");
        sb.append("  - High: ").append(report.highCount()).append("\n");
        sb.append("  - Medium: ").append(report.mediumCount()).append("\n");
        sb.append("  - Low: ").append(report.lowCount()).append("\n");
        sb.append("  - Info: ").append(report.infoCount()).append("\n\n");

        sb.append("## Validation Findings\n\n");
        for (ValidationFindingDto finding : report.findings()) {
            sb.append("- **").append(finding.severity()).append("** [").append(finding.findingId()).append("] ");
            sb.append(finding.description()).append("\n");
            if (finding.recommendedFix() != null) {
                sb.append("  - Fix: ").append(finding.recommendedFix()).append("\n");
            }
        }

        sb.append("\n## Compliance Scores\n\n");
        for (ComplianceScoreDto score : report.complianceScores()) {
            sb.append("- **").append(score.principle()).append("**: ").append(score.score()).append("/").append(score.maxScore()).append("\n");
        }

        sb.append("\n## Architecture Smells\n\n");
        for (ArchitectureSmellDto smell : report.smells()) {
            sb.append("- **").append(smell.smellType()).append("** [").append(smell.componentName()).append("]: ");
            sb.append(smell.description()).append("\n");
        }

        sb.append("\n## Risk Assessment\n\n");
        for (RiskAssessmentDto risk : report.risks()) {
            sb.append("- **").append(risk.riskCategory()).append("** (Score: ").append(risk.riskScore()).append("): ");
            sb.append(risk.description()).append("\n");
            if (risk.mitigation() != null) {
                sb.append("  - Mitigation: ").append(risk.mitigation()).append("\n");
            }
        }

        sb.append("\n## Requirement Coverage\n\n");
        long covered = report.coverage().stream().filter(RequirementCoverageDto::isCovered).count();
        sb.append("- **Covered**: ").append(covered).append("/").append(report.coverage().size()).append("\n\n");
        for (RequirementCoverageDto cov : report.coverage()) {
            sb.append("- ").append(cov.requirementId()).append(": ").append(cov.isCovered() ? "COVERED" : "UNCOVERED").append("\n");
        }

        return sb.toString();
    }

    private String generateHtml(ValidationReportDto report) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><title>Validation Report</title>");
        sb.append("<style>body{font-family:sans-serif;margin:20px}table{border-collapse:collapse;width:100%}th,td{border:1px solid #ddd;padding:8px;text-align:left}th{background:#f4f4f4}.critical{color:#d32f2f}.error{color:#e64a19}.warning{color:#f9a825}.info{color:#1976d2}</style>");
        sb.append("</head><body>");
        sb.append("<h1>Architecture Validation Report</h1>");
        sb.append("<h2>Executive Summary</h2>");
        sb.append("<table><tr><th>Metric</th><th>Value</th></tr>");
        sb.append("<tr><td>Valid</td><td>").append(report.isValid() ? "YES" : "NO").append("</td></tr>");
        sb.append("<tr><td>Compliance Score</td><td>").append(report.overallComplianceScore()).append("%</td></tr>");
        sb.append("<tr><td>Risk Score</td><td>").append(report.riskScore()).append("</td></tr>");
        sb.append("<tr><td>Coverage Score</td><td>").append(report.coverageScore()).append("%</td></tr>");
        sb.append("<tr><td>Total Findings</td><td>").append(report.totalFindings()).append("</td></tr>");
        sb.append("</table>");

        sb.append("<h2>Findings</h2><table><tr><th>ID</th><th>Severity</th><th>Category</th><th>Description</th><th>Fix</th></tr>");
        for (ValidationFindingDto f : report.findings()) {
            sb.append("<tr><td>").append(f.findingId()).append("</td>");
            sb.append("<td class=\"").append(f.severity().toString().toLowerCase()).append("\">").append(f.severity()).append("</td>");
            sb.append("<td>").append(f.category()).append("</td>");
            sb.append("<td>").append(f.description()).append("</td>");
            sb.append("<td>").append(f.recommendedFix() != null ? f.recommendedFix() : "-").append("</td></tr>");
        }
        sb.append("</table>");

        sb.append("<h2>Compliance Scores</h2><table><tr><th>Principle</th><th>Score</th><th>Passed</th><th>Failed</th></tr>");
        for (ComplianceScoreDto c : report.complianceScores()) {
            sb.append("<tr><td>").append(c.principle()).append("</td>");
            sb.append("<td>").append(c.score()).append("/").append(c.maxScore()).append("</td>");
            sb.append("<td>").append(c.passedRules()).append("</td>");
            sb.append("<td>").append(c.failedRules()).append("</td></tr>");
        }
        sb.append("</table>");

        sb.append("<h2>Architecture Smells</h2><table><tr><th>Type</th><th>Component</th><th>Severity</th><th>Description</th></tr>");
        for (ArchitectureSmellDto s : report.smells()) {
            sb.append("<tr><td>").append(s.smellType()).append("</td>");
            sb.append("<td>").append(s.componentName()).append("</td>");
            sb.append("<td>").append(s.severity()).append("</td>");
            sb.append("<td>").append(s.description()).append("</td></tr>");
        }
        sb.append("</table>");

        sb.append("<h2>Risk Assessment</h2><table><tr><th>Category</th><th>Score</th><th>Impact</th><th>Likelihood</th><th>Description</th><th>Mitigation</th></tr>");
        for (RiskAssessmentDto r : report.risks()) {
            sb.append("<tr><td>").append(r.riskCategory()).append("</td>");
            sb.append("<td>").append(r.riskScore()).append("</td>");
            sb.append("<td>").append(r.impact()).append("</td>");
            sb.append("<td>").append(r.likelihood()).append("</td>");
            sb.append("<td>").append(r.description()).append("</td>");
            sb.append("<td>").append(r.mitigation() != null ? r.mitigation() : "-").append("</td></tr>");
        }
        sb.append("</table>");

        sb.append("</body></html>");
        return sb.toString();
    }

    private ValidationRunDto toRunDto(ValidationRun run) {
        return ValidationRunDto.builder()
                .id(run.getId())
                .projectId(run.getProjectId())
                .modelId(run.getModelId())
                .architectureVersion(run.getArchitectureVersion())
                .recommendationVersion(run.getRecommendationVersion())
                .validationEngineVersion(run.getValidationEngineVersion())
                .executionTimeMs(run.getExecutionTimeMs())
                .metrics(run.getMetrics())
                .findingCount(run.getFindingCount())
                .totalRulesEvaluated(run.getTotalRulesEvaluated())
                .avgRuleEvalTimeMs(run.getAvgRuleEvalTimeMs())
                .maxRuleEvalTimeMs(run.getMaxRuleEvalTimeMs())
                .status(run.getStatus())
                .reportId(run.getReportId())
                .errorMessage(run.getErrorMessage())
                .createdAt(run.getCreatedAt())
                .build();
    }
}
