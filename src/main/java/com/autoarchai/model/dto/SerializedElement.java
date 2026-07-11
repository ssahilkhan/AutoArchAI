package com.autoarchai.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.Map;

@Builder
public record SerializedElement(
        @Schema(description = "Element ID as string") String id,
        @Schema(description = "Element type") String type,
        @Schema(description = "Element name") String name,
        @Schema(description = "Description") String description,
        @Schema(description = "Source decision ID") String sourceDecisionId,
        @Schema(description = "Source requirement ID") String sourceRequirementId,
        @Schema(description = "Attributes") Map<String, String> attributes,
        @Schema(description = "Metadata") Map<String, String> metadata) {
}
