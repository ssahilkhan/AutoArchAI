package com.autoarchai.model.graph;

import lombok.Builder;
import lombok.Getter;

import java.util.Map;
import java.util.UUID;

@Getter
@Builder
public class GraphEdge {
    private final UUID id;
    private final UUID sourceId;
    private final UUID targetId;
    private final String type;
    private final String description;
    private final Boolean isBidirectional;
    private final Map<String, String> metadata;
}
