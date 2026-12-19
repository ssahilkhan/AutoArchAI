package com.autoarchai.decision.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
public record DecisionCompareResult(
        @Schema(description = "Decisions added in the newer version") List<ArchitectureDecisionDto> added,
        @Schema(description = "Decisions removed in the newer version") List<ArchitectureDecisionDto> removed,
        @Schema(description = "Decisions modified between versions") List<ModifiedDecision> modified,
        @Schema(description = "Version of the older snapshot") Integer olderVersion,
        @Schema(description = "Version of the newer snapshot") Integer newerVersion) {

    @Builder
    public record ModifiedDecision(
            @Schema(description = "Decision ID") String decisionId,
            @Schema(description = "Previous state") ArchitectureDecisionDto previous,
            @Schema(description = "Current state") ArchitectureDecisionDto current) {
    }
}
