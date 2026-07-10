package com.autoarchai.reasoning.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
@Schema(description = "Duplicate requirements identified during reasoning")
public record RequirementDuplicateDto(
        @Schema(description = "Observation ID") UUID id,
        @Schema(description = "Duplicate requirement IDs") List<UUID> requirementIds,
        @Schema(description = "Duplicate requirement identifiers") List<String> requirementIdentifiers,
        @Schema(description = "Issue title") String title,
        @Schema(description = "Detailed explanation") String description,
        @Schema(description = "Why these are duplicates") String reason,
        @Schema(description = "Similar text evidence") String evidence,
        @Schema(description = "Confidence score (0.0-1.0)") Double confidence,
        @Schema(description = "Recommended merge action") String suggestion
) {}
