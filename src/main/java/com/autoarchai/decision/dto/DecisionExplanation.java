package com.autoarchai.decision.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
public record DecisionExplanation(
        @Schema(description = "Decision ID") String decisionId,
        @Schema(description = "WHY this decision was made") String why,
        @Schema(description = "Evidence supporting the decision") String evidence,
        @Schema(description = "Trade-offs considered") List<String> tradeOffs,
        @Schema(description = "Alternative decisions considered") List<String> alternatives,
        @Schema(description = "Confidence level") Double confidence,
        @Schema(description = "Engineering references") List<String> engineeringReferences,
        @Schema(description = "Whether AI was consulted") boolean aiConsulted,
        @Schema(description = "AI recommendation if available") String aiRecommendation,
        @Schema(description = "Whether rule engine agreed with AI") boolean ruleAiAgreement) {
}
