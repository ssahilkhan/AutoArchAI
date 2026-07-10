package com.autoarchai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.UUID;

@Builder
@Schema(description = "Detected document section")
public record RequirementSectionDto(
        @Schema(description = "Section unique identifier") UUID id,
        @Schema(description = "Document ID") UUID documentId,
        @Schema(description = "Section number (e.g. 1.1, 2.3.4)", example = "1.1") String sectionNumber,
        @Schema(description = "Section title") String sectionTitle,
        @Schema(description = "Hierarchy level (1 = top, 2 = subsection, etc.)") Integer sectionLevel,
        @Schema(description = "Parent section ID") UUID parentSectionId,
        @Schema(description = "Start page number") Integer startPage,
        @Schema(description = "End page number") Integer endPage
) {}
