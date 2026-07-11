package com.autoarchai.itre.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
public record TechnologyRecommendationExportDto(
        @Schema(description = "Format version") String formatVersion,
        @Schema(description = "Project ID") String projectId,
        @Schema(description = "Model ID") String modelId,
        @Schema(description = "Recommendations") List<ExportedRecommendation> recommendations,
        @Schema(description = "Summary") TechnologyRecommendationSummaryDto summary
) {
    @Builder
    public record ExportedRecommendation(
            @Schema(description = "Technology name") String technologyName,
            @Schema(description = "Category") String category,
            @Schema(description = "Reason") String reason,
            @Schema(description = "Confidence") double confidence,
            @Schema(description = "Priority") String priority,
            @Schema(description = "Status") String status,
            @Schema(description = "Alternatives") List<ExportedAlternative> alternatives,
            @Schema(description = "Explanation") ExportedExplanation explanation
    ) {}

    @Builder
    public record ExportedAlternative(
            @Schema(description = "Technology name") String technologyName,
            @Schema(description = "Category") String category,
            @Schema(description = "Rank") int rank,
            @Schema(description = "Pros") String pros,
            @Schema(description = "Cons") String cons,
            @Schema(description = "Trade-offs") String tradeOffs,
            @Schema(description = "When to choose") String whenToChoose,
            @Schema(description = "Confidence") double confidence
    ) {}

    @Builder
    public record ExportedExplanation(
            @Schema(description = "Why") String why,
            @Schema(description = "Why not") String whyNot,
            @Schema(description = "Evidence") String evidence,
            @Schema(description = "Trade-offs") String tradeOffs,
            @Schema(description = "Architecture references") String architectureReferences,
            @Schema(description = "Engineering rules") String engineeringRules
    ) {}
}
