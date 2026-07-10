package com.autoarchai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Builder
@Schema(description = "Detected requirement from a document")
public record RequirementDto(
        @Schema(description = "Requirement unique identifier") UUID id,
        @Schema(description = "Document ID this requirement belongs to") UUID documentId,
        @Schema(description = "Section ID this requirement belongs to") UUID sectionId,
        @Schema(description = "Requirement type classification") String requirementType,
        @Schema(description = "Generated requirement identifier (e.g. FR-001)", example = "FR-001") String requirementIdentifier,
        @Schema(description = "Requirement title/summary") String title,
        @Schema(description = "Full requirement description") String description,
        @Schema(description = "Priority level") String priority,
        @Schema(description = "Confidence score (0-100)") Double confidenceScore,
        @Schema(description = "Page number in document") Integer pageNumber,
        @Schema(description = "Line number in document") Integer lineNumber,
        @Schema(description = "Parent requirement ID for hierarchy") UUID parentRequirementId,
        @Schema(description = "Processing status") String status,
        @Schema(description = "Extracted keywords") List<RequirementKeywordDto> keywords,
        @Schema(description = "Creation timestamp") LocalDateTime createdAt,
        @Schema(description = "Last update timestamp") LocalDateTime updatedAt
) {}
