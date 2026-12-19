package com.autoarchai.reasoning.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
@Schema(description = "A conflict between requirements identified during reasoning")
public record RequirementConflictDto(
        @Schema(description = "Observation ID") UUID id,
        @Schema(description = "Conflicting requirement IDs") List<UUID> requirementIds,
        @Schema(description = "Conflicting requirement identifiers") List<String> requirementIdentifiers,
        @Schema(description = "Issue title") String title,
        @Schema(description = "Detailed explanation") String description,
        @Schema(description = "Nature of the conflict") String reason,
        @Schema(description = "Specific contradictory statements") String evidence,
        @Schema(description = "Confidence score (0.0-1.0)") Double confidence,
        @Schema(description = "Recommended resolution") String suggestion
) {}
