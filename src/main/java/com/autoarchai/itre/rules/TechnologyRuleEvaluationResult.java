package com.autoarchai.itre.rules;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
public record TechnologyRuleEvaluationResult(
        @Schema(description = "Rule ID") String ruleId,
        @Schema(description = "Rule group") String ruleGroup,
        @Schema(description = "Rule priority") Integer priority,
        @Schema(description = "Recommended technology ID") String recommendation,
        @Schema(description = "Alternative technology IDs") List<String> alternatives,
        @Schema(description = "Rationale") String rationale,
        @Schema(description = "Whether rule matched") Boolean matched,
        @Schema(description = "Which field triggered the match") String matchedOn
) {
    @Builder
    public record EvaluationSummary(
            @Schema(description = "Matched rules") List<TechnologyRuleEvaluationResult> matchedRules,
            @Schema(description = "Unmatched rules") List<TechnologyRuleEvaluationResult> unmatchedRules,
            @Schema(description = "Total rules evaluated") int totalRulesEvaluated,
            @Schema(description = "Number of matched rules") int matchedCount
    ) {}
}
