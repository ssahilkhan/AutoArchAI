package com.autoarchai.avce.dto;

import com.autoarchai.avce.entity.FindingSeverity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record ValidationReportDto(
        @Schema(description = "Report identifier") UUID id,
        @Schema(description = "Project identifier") UUID projectId,
        @Schema(description = "Model identifier") UUID modelId,
        @Schema(description = "Total findings count") Integer totalFindings,
        @Schema(description = "Critical findings count") Integer criticalCount,
        @Schema(description = "Error findings count") Integer errorCount,
        @Schema(description = "Warning findings count") Integer warningCount,
        @Schema(description = "Info findings count") Integer infoCount,
        @Schema(description = "Overall compliance score (0-100)") Double overallComplianceScore,
        @Schema(description = "Risk score (0-100)") Double riskScore,
        @Schema(description = "Requirement coverage score (0-100)") Double coverageScore,
        @Schema(description = "Whether the architecture is valid") Boolean isValid,
        @Schema(description = "Validation execution time in milliseconds") Long executionTimeMs,
        @Schema(description = "Validation findings") List<ValidationFindingDto> findings,
        @Schema(description = "Compliance scores") List<ComplianceScoreDto> complianceScores,
        @Schema(description = "Architecture smells") List<ArchitectureSmellDto> smells,
        @Schema(description = "Risk assessments") List<RiskAssessmentDto> risks,
        @Schema(description = "Requirement coverage") List<RequirementCoverageDto> coverage,
        @Schema(description = "Technology compatibility checks") List<TechnologyCompatibilityDto> technologyChecks
) {}
