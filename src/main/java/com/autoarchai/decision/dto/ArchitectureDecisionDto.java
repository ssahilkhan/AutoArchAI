package com.autoarchai.decision.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record ArchitectureDecisionDto(
        @Schema(description = "Internal ID") UUID id,
        @Schema(description = "Human-readable decision ID") String decisionId,
        @Schema(description = "Decision name") String decisionName,
        @Schema(description = "Reason for the decision") String reason,
        @Schema(description = "Supporting requirements") String supportingRequirements,
        @Schema(description = "Supporting engineering rules") String supportingRules,
        @Schema(description = "Supporting AI observation") String supportingAiObservation,
        @Schema(description = "Confidence score (0.0-1.0)") Double confidence,
        @Schema(description = "Priority level") String priority,
        @Schema(description = "Status") String status,
        @Schema(description = "Conflict resolution notes") String conflictResolutionNote,
        @Schema(description = "Decision version") Integer version,
        @Schema(description = "Creation timestamp") LocalDateTime createdAt,
        @Schema(description = "Last update timestamp") LocalDateTime updatedAt) {
}
