package com.autoarchai.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.Map;
import java.util.UUID;

@Builder
public record GraphNodeDto(
        @Schema(description = "Node ID") UUID id,
        @Schema(description = "Node type") String type,
        @Schema(description = "Node name") String name,
        @Schema(description = "Node description") String description,
        @Schema(description = "In-degree (incoming edges)") Integer inDegree,
        @Schema(description = "Out-degree (outgoing edges)") Integer outDegree,
        @Schema(description = "Attributes") Map<String, String> attributes) {
}
