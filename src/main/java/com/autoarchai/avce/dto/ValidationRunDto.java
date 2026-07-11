package com.autoarchai.avce.dto;

import com.autoarchai.avce.entity.ValidationRunStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record ValidationRunDto(
        @Schema(description = "Validation run identifier") UUID id,
        @Schema(description = "Project identifier") UUID projectId,
        @Schema(description = "Architecture model identifier") UUID modelId,
        @Schema(description = "Architecture model version") String architectureVersion,
        @Schema(description = "Technology recommendation version") String recommendationVersion,
        @Schema(description = "Validation engine version") String validationEngineVersion,
        @Schema(description = "Execution time in milliseconds") Long executionTimeMs,
        @Schema(description = "Evaluation metrics as JSON") String metrics,
        @Schema(description = "Total number of findings") Integer findingCount,
        @Schema(description = "Total compliance rules evaluated across all principles") Integer totalRulesEvaluated,
        @Schema(description = "Average rule evaluation time in milliseconds") Double avgRuleEvalTimeMs,
        @Schema(description = "Maximum rule evaluation time in milliseconds") Long maxRuleEvalTimeMs,
        @Schema(description = "Run status") ValidationRunStatus status,
        @Schema(description = "Associated validation report ID") UUID reportId,
        @Schema(description = "Error message if run failed") String errorMessage,
        @Schema(description = "Run timestamp") LocalDateTime createdAt
) {}
