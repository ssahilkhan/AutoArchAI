package com.autoarchai.aqie.dto;

import com.autoarchai.aqie.entity.EvaluationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.Map;

@Builder
public record QualityMetricsDto(
    @Schema(description = "Total evaluations performed") Long totalEvaluations,
    @Schema(description = "Total execution time in milliseconds") Long totalExecutionTimeMs,
    @Schema(description = "Average execution time in milliseconds") Double averageExecutionTimeMs,
    @Schema(description = "Total quality dimensions evaluated across all runs") Long totalDimensionsEvaluated,
    @Schema(description = "Total recommendations generated across all runs") Long totalRecommendationsGenerated,
    @Schema(description = "Total technical debt items found across all runs") Long totalDebtItemsFound,
    @Schema(description = "Average quality score across all evaluations") Double averageQualityScore,
    @Schema(description = "Evaluations by status") Map<EvaluationStatus, Long> evaluationsByStatus
) {}
