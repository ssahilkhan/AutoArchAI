package com.autoarchai.aqie.dto;

import com.autoarchai.aqie.entity.QualityDimension;
import com.autoarchai.aqie.entity.RecommendationPriority;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
public record QualityRecommendationDto(
    @Schema(description = "Title of the recommendation") String title,
    @Schema(description = "Description of the recommendation") String description,
    @Schema(description = "Reason for this recommendation") String reason,
    @Schema(description = "Expected quality improvement percentage") Double expectedImprovement,
    @Schema(description = "Quality dimensions this recommendation affects") List<QualityDimension> affectedDimensions,
    @Schema(description = "Priority level") RecommendationPriority priority,
    @Schema(description = "Supporting evidence") String supportingEvidence,
    @Schema(description = "Affected components") List<String> affectedComponents
) {}
