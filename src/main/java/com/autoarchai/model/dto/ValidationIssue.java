package com.autoarchai.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.UUID;

@Builder
public record ValidationIssue(
        @Schema(description = "Issue severity") String severity,
        @Schema(description = "Issue code") String code,
        @Schema(description = "Issue message") String message,
        @Schema(description = "Related element ID") UUID elementId,
        @Schema(description = "Related element name") String elementName,
        @Schema(description = "Related relationship ID") UUID relationshipId) {
}
