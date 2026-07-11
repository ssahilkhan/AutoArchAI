package com.autoarchai.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;
import java.util.Map;

@Builder
public record SerializedModel(
        @Schema(description = "Format version") String formatVersion,
        @Schema(description = "Model metadata") SerializedModelMetadata metadata,
        @Schema(description = "Architecture elements") List<SerializedElement> elements,
        @Schema(description = "Architecture relationships") List<SerializedRelationship> relationships) {
}
