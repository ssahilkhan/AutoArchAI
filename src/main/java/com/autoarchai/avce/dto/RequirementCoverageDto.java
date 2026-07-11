package com.autoarchai.avce.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
public record RequirementCoverageDto(
        @Schema(description = "Requirement identifier") String requirementId,
        @Schema(description = "Requirement title") String requirementTitle,
        @Schema(description = "Whether the requirement is covered") Boolean isCovered,
        @Schema(description = "Decisions covering this requirement") List<String> coveredByDecisions,
        @Schema(description = "Elements covering this requirement") List<String> coveredByElements,
        @Schema(description = "Technologies covering this requirement") List<String> coveredByTechnologies,
        @Schema(description = "Coverage gaps") List<String> coverageGaps
) {}
