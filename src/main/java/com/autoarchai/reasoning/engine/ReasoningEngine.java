package com.autoarchai.reasoning.engine;

import com.autoarchai.dto.ParseResultDto;
import com.autoarchai.dto.RequirementDto;
import com.autoarchai.dto.RequirementRelationshipDto;

import java.util.List;
import java.util.UUID;

public interface ReasoningEngine {

    ReasoningResult reason(
            UUID documentId, UUID projectId, ParseResultDto parseResult,
            String providerName, String promptTemplateId);

    List<com.autoarchai.reasoning.entity.ReasoningObservation> analyzeRequirementSet(
            List<RequirementDto> requirements,
            List<RequirementRelationshipDto> relationships,
            UUID documentId, UUID projectId, String providerName);
}
