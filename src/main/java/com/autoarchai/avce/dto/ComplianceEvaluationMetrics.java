package com.autoarchai.avce.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record ComplianceEvaluationMetrics(
        @Schema(description = "Total number of rules evaluated") Integer rulesEvaluated,
        @Schema(description = "Number of rules that passed") Integer rulesPassed,
        @Schema(description = "Number of rules that failed") Integer rulesFailed,
        @Schema(description = "Number of critical violations found") Integer criticalViolations,
        @Schema(description = "Number of warnings (MEDIUM severity findings)") Integer warnings,
        @Schema(description = "Total execution time in milliseconds") Long totalExecutionTimeMs,
        @Schema(description = "Average time per rule evaluation in milliseconds") Double averageRuleEvaluationTimeMs,
        @Schema(description = "Validation coverage percentage (0.0-100.0)") Double validationCoverage
) {}
