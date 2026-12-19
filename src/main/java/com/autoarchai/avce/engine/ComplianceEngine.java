package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.ComplianceScoreDto;
import com.autoarchai.avce.entity.CompliancePrinciple;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import java.util.List;

public interface ComplianceEngine {
    List<ComplianceScoreDto> evaluateCompliance(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships);
    ComplianceScoreDto evaluatePrinciple(CompliancePrinciple principle, List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships);
}
