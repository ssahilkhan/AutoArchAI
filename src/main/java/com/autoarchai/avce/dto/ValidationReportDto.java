package com.autoarchai.avce.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Builder
public record ValidationReportDto(
        @Schema(description = "Report identifier") UUID id,
        @Schema(description = "Validation run identifier") UUID validationRunId,
        @Schema(description = "Project identifier") UUID projectId,
        @Schema(description = "Model identifier") UUID modelId,

        @Schema(description = "Validation engine version") String validationEngineVersion,
        @Schema(description = "Architecture model version") String architectureVersion,
        @Schema(description = "Technology recommendation version") String recommendationVersion,
        @Schema(description = "Report generation timestamp") LocalDateTime createdAt,

        @Schema(description = "Total findings count") Integer totalFindings,
        @Schema(description = "Critical findings count") Integer criticalCount,
        @Schema(description = "High severity findings count") Integer highCount,
        @Schema(description = "Medium severity findings count") Integer mediumCount,
        @Schema(description = "Low severity findings count") Integer lowCount,
        @Schema(description = "Info findings count") Integer infoCount,

        @Schema(description = "Overall compliance score (0-100)") Double overallComplianceScore,
        @Schema(description = "Risk score (0-100)") Double riskScore,
        @Schema(description = "Requirement coverage score (0-100)") Double coverageScore,
        @Schema(description = "Whether the architecture is valid") Boolean isValid,
        @Schema(description = "Validation execution time in milliseconds") Long executionTimeMs,

        @Schema(description = "Total compliance rules evaluated across all principles") Integer totalRulesEvaluated,
        @Schema(description = "Total compliance rules passed") Integer totalRulesPassed,
        @Schema(description = "Total compliance rules failed") Integer totalRulesFailed,
        @Schema(description = "Number of architecture smells detected") Integer smellCount,
        @Schema(description = "Number of technology compatibility checks") Integer technologyCheckCount,

        @Schema(description = "Validation findings") List<ValidationFindingDto> findings,
        @Schema(description = "Compliance scores per principle") List<ComplianceScoreDto> complianceScores,
        @Schema(description = "Architecture smells") List<ArchitectureSmellDto> smells,
        @Schema(description = "Risk assessments") List<RiskAssessmentDto> risks,
        @Schema(description = "Requirement coverage") List<RequirementCoverageDto> coverage,
        @Schema(description = "Technology compatibility checks") List<TechnologyCompatibilityDto> technologyChecks
) {}
