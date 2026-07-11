package com.autoarchai.itre.knowledge;

import com.autoarchai.itre.entity.enums.TechnologyCategory;
import com.autoarchai.itre.knowledge.enums.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
public record TechnologyEntry(
        @Schema(description = "Unique technology identifier") String id,
        @Schema(description = "Technology name") String name,
        @Schema(description = "Technology category") TechnologyCategory category,
        @Schema(description = "Description") String description,
        @Schema(description = "Strengths") List<String> strengths,
        @Schema(description = "Weaknesses") List<String> weaknesses,
        @Schema(description = "Typical use cases") List<String> typicalUseCases,
        @Schema(description = "Prerequisites") List<String> prerequisites,
        @Schema(description = "Performance characteristics") String performanceCharacteristics,
        @Schema(description = "Scalability rating") ScalabilityRating scalability,
        @Schema(description = "Maintainability rating") MaintainabilityRating maintainability,
        @Schema(description = "Security rating") SecurityRating security,
        @Schema(description = "Licensing") String licensing,
        @Schema(description = "Learning curve") LearningCurve learningCurve,
        @Schema(description = "Maturity level") MaturityLevel maturity,
        @Schema(description = "Supported platforms") List<String> supportedPlatforms,
        @Schema(description = "Documentation URL") String documentationUrl,
        @Schema(description = "Known compatibility issues") List<String> knownIncompatibilities
) {}
