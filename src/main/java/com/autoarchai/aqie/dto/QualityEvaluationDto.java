package com.autoarchai.aqie.dto;

import com.autoarchai.aqie.entity.EvaluationStatus;
import com.autoarchai.aqie.entity.QualityDimension;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Builder
public record QualityEvaluationDto(
    @Schema(description = "Evaluation identifier") java.util.UUID id,
    @Schema(description = "Project identifier") java.util.UUID projectId,
    @Schema(description = "Validation report identifier used") java.util.UUID validationReportId,
    @Schema(description = "Architecture model identifier used") java.util.UUID architectureModelId,
    @Schema(description = "Evaluation status") EvaluationStatus evaluationStatus,
    @Schema(description = "Overall quality score (0-100)") Double overallQualityScore,
    @Schema(description = "Number of dimensions evaluated") Integer totalDimensionsEvaluated,
    @Schema(description = "Number of recommendations generated") Integer totalRecommendations,
    @Schema(description = "Number of technical debt items found") Integer totalDebtItems,
    @Schema(description = "Execution time in milliseconds") Long executionTimeMs,
    @Schema(description = "Dimension scores") List<QualityDimensionScoreDto> dimensionScores,
    @Schema(description = "Technical debt items") List<TechnicalDebtItemDto> debtItems,
    @Schema(description = "Quality recommendations") List<QualityRecommendationDto> recommendations,
    @Schema(description = "Scores by dimension for quick lookup") Map<QualityDimension, Double> scoresByDimension,
    @Schema(description = "When the evaluation was created") LocalDateTime createdAt
) {}
