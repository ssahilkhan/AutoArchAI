package com.autoarchai.decision.dto;

import lombok.Builder;

@Builder
public record ConflictResolutionResult(
        String decisionId,
        String ruleRecommendation,
        String aiRecommendation,
        boolean conflictExists,
        boolean ruleSelected,
        String resolutionReason,
        Double finalConfidence) {
}
