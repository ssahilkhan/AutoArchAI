package com.autoarchai.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Builder
public record ArchitectureRelationshipDto(
        @Schema(description = "Relationship UUID") UUID id,
        @Schema(description = "Source element ID") UUID sourceElementId,
        @Schema(description = "Target element ID") UUID targetElementId,
        @Schema(description = "Relationship type") String relationshipType,
        @Schema(description = "Relationship description") String description,
        @Schema(description = "Is bidirectional") Boolean isBidirectional,
        @Schema(description = "Metadata") Map<String, String> metadata,
        @Schema(description = "Creation timestamp") LocalDateTime createdAt) {
}
