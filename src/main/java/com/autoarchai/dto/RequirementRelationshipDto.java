package com.autoarchai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.UUID;

@Builder
@Schema(description = "Relationship between two requirements")
public record RequirementRelationshipDto(
        @Schema(description = "Relationship unique identifier") UUID id,
        @Schema(description = "Source requirement ID") UUID sourceRequirementId,
        @Schema(description = "Source requirement identifier", example = "FR-001") String sourceRequirementIdentifier,
        @Schema(description = "Target requirement ID") UUID targetRequirementId,
        @Schema(description = "Target requirement identifier", example = "FR-002") String targetRequirementIdentifier,
        @Schema(description = "Relationship type") String relationshipType
) {}
