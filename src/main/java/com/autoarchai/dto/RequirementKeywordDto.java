package com.autoarchai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.UUID;

@Builder
@Schema(description = "Extracted keyword from a requirement")
public record RequirementKeywordDto(
        @Schema(description = "Keyword unique identifier") UUID id,
        @Schema(description = "Requirement ID") UUID requirementId,
        @Schema(description = "Keyword text", example = "Authentication") String keyword,
        @Schema(description = "Keyword weight/significance score", example = "2.5") Double weight
) {}
