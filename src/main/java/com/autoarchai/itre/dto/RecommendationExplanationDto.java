package com.autoarchai.itre.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record RecommendationExplanationDto(
        @Schema(description = "Explanation ID") String id,
        @Schema(description = "Why this technology was recommended") String why,
        @Schema(description = "Why alternatives were not chosen") String whyNot,
        @Schema(description = "Supporting evidence") String evidence,
        @Schema(description = "Trade-offs analysis") String tradeOffs,
        @Schema(description = "Architecture model references") String architectureReferences,
        @Schema(description = "Engineering rules references") String engineeringRules,
        @Schema(description = "Whether AI was consulted") Boolean aiConsulted,
        @Schema(description = "AI recommendation if available") String aiRecommendation,
        @Schema(description = "Whether rule engine and AI agreed") Boolean ruleAiAgreement
) {}
