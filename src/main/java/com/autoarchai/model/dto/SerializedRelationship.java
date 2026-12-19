package com.autoarchai.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.Map;

@Builder
public record SerializedRelationship(
        @Schema(description = "Relationship ID as string") String id,
        @Schema(description = "Source element ID") String sourceId,
        @Schema(description = "Target element ID") String targetId,
        @Schema(description = "Relationship type") String type,
        @Schema(description = "Description") String description,
        @Schema(description = "Is bidirectional") Boolean bidirectional,
        @Schema(description = "Metadata") Map<String, String> metadata) {
}
