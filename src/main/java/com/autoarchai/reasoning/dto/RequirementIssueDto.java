package com.autoarchai.reasoning.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
@Schema(description = "A single issue identified during AI reasoning")
public record RequirementIssueDto(
        @Schema(description = "Observation ID") UUID id,
        @Schema(description = "Related requirement ID") UUID requirementId,
        @Schema(description = "Issue type: MISSING_REQUIREMENT, AMBIGUOUS_REQUIREMENT, CONFLICTING_REQUIREMENT, DUPLICATE_REQUIREMENT, INCOMPLETE_REQUIREMENT, INCONSISTENT_REQUIREMENT, CROSS_REFERENCE_ISSUE, COMPLETENESS_GAP")
        String type,
        @Schema(description = "Short descriptive title") String title,
        @Schema(description = "Detailed explanation") String description,
        @Schema(description = "Why this was identified") String reason,
        @Schema(description = "Specific evidence from requirements") String evidence,
        @Schema(description = "Related requirement IDs") List<UUID> supportingRequirementIds,
        @Schema(description = "Confidence score (0.0-1.0)") Double confidence,
        @Schema(description = "Recommended action") String suggestion
) {}
