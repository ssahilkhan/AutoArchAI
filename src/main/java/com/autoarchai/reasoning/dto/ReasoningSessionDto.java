package com.autoarchai.reasoning.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Schema(description = "A reasoning session record")
public record ReasoningSessionDto(
        @Schema(description = "Session ID") UUID id,
        @Schema(description = "Document ID") UUID documentId,
        @Schema(description = "Project ID") UUID projectId,
        @Schema(description = "Prompt version used") String promptVersion,
        @Schema(description = "AI provider used") String aiProvider,
        @Schema(description = "Processing time in milliseconds") long processingTimeMs,
        @Schema(description = "Token usage") Integer tokenUsage,
        @Schema(description = "Number of requirements analyzed") int requirementsInputCount,
        @Schema(description = "Validation status") String validationStatus,
        @Schema(description = "Number of observations found") int observationCount,
        @Schema(description = "Session creation timestamp") LocalDateTime createdAt
) {}
