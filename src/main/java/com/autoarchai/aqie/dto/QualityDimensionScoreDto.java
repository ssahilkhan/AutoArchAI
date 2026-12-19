package com.autoarchai.aqie.dto;

import com.autoarchai.aqie.entity.QualityDimension;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
public record QualityDimensionScoreDto(
    @Schema(description = "Quality dimension evaluated") QualityDimension dimension,
    @Schema(description = "Raw score (0-100)") Double rawScore,
    @Schema(description = "Weighted score after applying dimension weight") Double weightedScore,
    @Schema(description = "Weight applied to this dimension") Double weight,
    @Schema(description = "Supporting evidence for the score") String evidence,
    @Schema(description = "Rule references that influenced the score") String ruleReferences,
    @Schema(description = "Validation references that influenced the score") String validationReferences,
    @Schema(description = "Technology references that influenced the score") String technologyReferences,
    @Schema(description = "Architecture references that influenced the score") String architectureReferences,
    @Schema(description = "Confidence in the score (0.0-1.0)") Double confidence
) {}
