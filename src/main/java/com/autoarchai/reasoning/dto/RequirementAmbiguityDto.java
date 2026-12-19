package com.autoarchai.reasoning.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.UUID;

@Builder
@Schema(description = "An ambiguous requirement identified during reasoning")
public record RequirementAmbiguityDto(
        @Schema(description = "Observation ID") UUID id,
        @Schema(description = "Requirement ID") UUID requirementId,
        @Schema(description = "Requirement identifier (e.g. FR-001)") String requirementIdentifier,
        @Schema(description = "Issue title") String title,
        @Schema(description = "Detailed explanation") String description,
        @Schema(description = "Why this is ambiguous") String reason,
        @Schema(description = "Vague terms found") String evidence,
        @Schema(description = "Confidence score (0.0-1.0)") Double confidence,
        @Schema(description = "Recommended clarification") String suggestion
) {}
