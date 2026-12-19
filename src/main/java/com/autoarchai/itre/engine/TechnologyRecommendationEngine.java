package com.autoarchai.itre.engine;

import com.autoarchai.decision.entity.ArchitectureDecision;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface TechnologyRecommendationEngine {

    RecommendationEngine.RecommendationResult generateRecommendations(
            UUID projectId, UUID modelId,
            List<ArchitectureDecision> decisions,
            Map<String, Object> context,
            List<String> aiObservations);
}
