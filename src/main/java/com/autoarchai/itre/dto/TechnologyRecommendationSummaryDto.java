package com.autoarchai.itre.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
public record TechnologyRecommendationSummaryDto(
        @Schema(description = "Total recommendations") int totalRecommendations,
        @Schema(description = "Recommendations by category") java.util.Map<String, Integer> byCategory,
        @Schema(description = "Average confidence score") double averageConfidence,
        @Schema(description = "Rules triggered count") int rulesTriggered,
        @Schema(description = "AI suggestions used count") int aiSuggestionsUsed,
        @Schema(description = "Compatibility issues count") int compatibilityIssues,
        @Schema(description = "Total alternatives generated") int alternativesGenerated
) {}
