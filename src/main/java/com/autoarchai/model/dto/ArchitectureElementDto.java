package com.autoarchai.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Builder
public record ArchitectureElementDto(
        @Schema(description = "Element UUID") UUID id,
        @Schema(description = "Element type") String elementType,
        @Schema(description = "Element name") String name,
        @Schema(description = "Element description") String description,
        @Schema(description = "Source decision ID") String sourceDecisionId,
        @Schema(description = "Source requirement ID") String sourceRequirementId,
        @Schema(description = "Custom attributes") Map<String, String> attributes,
        @Schema(description = "Metadata") Map<String, String> metadata,
        @Schema(description = "Creation timestamp") LocalDateTime createdAt) {
}
