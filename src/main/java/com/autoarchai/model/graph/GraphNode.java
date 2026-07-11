package com.autoarchai.model.graph;

import lombok.Builder;
import lombok.Getter;

import java.util.Map;
import java.util.UUID;

@Getter
@Builder
public class GraphNode {
    private final UUID id;
    private final String type;
    private final String name;
    private final String description;
    private final String sourceDecisionId;
    private final String sourceRequirementId;
    private final Map<String, String> attributes;
    private final Map<String, String> metadata;
}
