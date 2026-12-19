package com.autoarchai.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Builder
public record ArchitectureGraphDto(
        @Schema(description = "Model ID") UUID modelId,
        @Schema(description = "All nodes in the graph") List<GraphNodeDto> nodes,
        @Schema(description = "All edges in the graph") List<GraphEdgeDto> edges,
        @Schema(description = "Node count") Integer nodeCount,
        @Schema(description = "Edge count") Integer edgeCount,
        @Schema(description = "Nodes grouped by type") Map<String, Integer> nodesByType,
        @Schema(description = "Edges grouped by type") Map<String, Integer> edgesByType) {
}
