package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.RequirementCoverageDto;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import com.autoarchai.decision.entity.ArchitectureDecision;
import com.autoarchai.itre.entity.TechnologyRecommendation;
import java.util.List;

public interface CoverageAnalyzer {
    List<RequirementCoverageDto> analyzeCoverage(
            List<ArchitectureElement> elements,
            List<ArchitectureRelationship> relationships,
            List<ArchitectureDecision> decisions,
            List<TechnologyRecommendation> recommendations,
            List<String> requirementIds);
}
