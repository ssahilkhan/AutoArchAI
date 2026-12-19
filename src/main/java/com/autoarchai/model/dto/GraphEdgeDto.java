package com.autoarchai.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.Map;
import java.util.UUID;

@Builder
public record GraphEdgeDto(
        @Schema(description = "Edge ID") UUID id,
        @Schema(description = "Source node ID") UUID sourceId,
        @Schema(description = "Target node ID") UUID targetId,
        @Schema(description = "Edge type") String type,
        @Schema(description = "Is bidirectional") Boolean bidirectional,
        @Schema(description = "Description") String description,
        @Schema(description = "Metadata") Map<String, String> metadata) {
}
