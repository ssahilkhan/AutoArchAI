package com.autoarchai.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Builder
public record ArchitectureModelDto(
        @Schema(description = "Model UUID") UUID id,
        @Schema(description = "Project UUID") UUID projectId,
        @Schema(description = "Model name") String modelName,
        @Schema(description = "Model description") String description,
        @Schema(description = "Model version") Integer version,
        @Schema(description = "Decision version used for generation") Integer decisionVersion,
        @Schema(description = "Reason for generation") String generationReason,
        @Schema(description = "Total element count") Integer elementCount,
        @Schema(description = "Total relationship count") Integer relationshipCount,
        @Schema(description = "Is model valid") Boolean isValid,
        @Schema(description = "Validation error count") Integer validationErrorCount,
        @Schema(description = "Elements in this model") List<ArchitectureElementDto> elements,
        @Schema(description = "Relationships in this model") List<ArchitectureRelationshipDto> relationships,
        @Schema(description = "Creation timestamp") LocalDateTime createdAt,
        @Schema(description = "Last update timestamp") LocalDateTime updatedAt) {
}
