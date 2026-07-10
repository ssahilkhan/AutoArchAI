package com.autoarchai.reasoning.model;

import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record KnowledgeRequirement(
        UUID id,
        String requirementIdentifier,
        String type,
        String title,
        String description,
        String priority,
        List<String> relationships,
        List<String> keywords,
        double confidence,
        String sectionNumber,
        String sectionTitle,
        UUID parentRequirementId,
        List<UUID> childRequirementIds,
        List<UUID> dependencyIds
) {}
