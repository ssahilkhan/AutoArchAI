package com.autoarchai.itre.dto;

import com.autoarchai.itre.entity.enums.TechnologyCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record TechnologyAlternativeDto(
        @Schema(description = "Alternative ID") String id,
        @Schema(description = "Technology name") String technologyName,
        @Schema(description = "Technology category") TechnologyCategory category,
        @Schema(description = "Rank (1 = best alternative)") Integer rank,
        @Schema(description = "Pros") String pros,
        @Schema(description = "Cons") String cons,
        @Schema(description = "Trade-offs") String tradeOffs,
        @Schema(description = "When to choose this instead") String whenToChoose,
        @Schema(description = "Confidence score") Double confidence
) {}
