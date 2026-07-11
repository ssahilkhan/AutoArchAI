package com.autoarchai.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record SerializedModelMetadata(
        @Schema(description = "Model ID") UUID id,
        @Schema(description = "Project ID") UUID projectId,
        @Schema(description = "Model name") String modelName,
        @Schema(description = "Description") String description,
        @Schema(description = "Version") Integer version,
        @Schema(description = "Decision version") Integer decisionVersion,
        @Schema(description = "Generation reason") String generationReason,
        @Schema(description = "Element count") Integer elementCount,
        @Schema(description = "Relationship count") Integer relationshipCount,
        @Schema(description = "Is valid") Boolean isValid,
        @Schema(description = "Created at") LocalDateTime createdAt,
        @Schema(description = "Updated at") LocalDateTime updatedAt) {
}
