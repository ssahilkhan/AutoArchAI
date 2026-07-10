package com.autoarchai.decision.dto;

import lombok.Builder;

import java.util.List;

@Builder
public record RuleEvaluationResult(
        String ruleId,
        String ruleGroup,
        int priority,
        String recommendation,
        String rationale,
        boolean matched,
        String matchedOn) {

    @Builder
    public record EvaluationSummary(
            List<RuleEvaluationResult> matchedRules,
            List<RuleEvaluationResult> unmatchedRules,
            int totalRulesEvaluated,
            int matchedCount) {
    }
}
