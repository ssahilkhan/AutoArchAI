package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.RiskAssessmentDto;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import java.util.List;

public interface RiskAssessor {
    List<RiskAssessmentDto> assessRisks(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships);
}
