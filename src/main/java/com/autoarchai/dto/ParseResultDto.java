package com.autoarchai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
@Schema(description = "Result of document parsing")
public record ParseResultDto(
        @Schema(description = "Number of sections detected") int sectionCount,
        @Schema(description = "Number of requirements extracted") int requirementCount,
        @Schema(description = "Number of relationships built") int relationshipCount,
        @Schema(description = "Number of keywords extracted") int keywordCount,
        @Schema(description = "Processing time in milliseconds") long processingTimeMs,
        @Schema(description = "Detected sections") List<RequirementSectionDto> sections,
        @Schema(description = "Extracted requirements") List<RequirementDto> requirements,
        @Schema(description = "Built relationships") List<RequirementRelationshipDto> relationships
) {}
