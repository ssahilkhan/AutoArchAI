package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.ArchitectureSmellDto;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import java.util.List;

public interface SmellDetector {
    List<ArchitectureSmellDto> detectSmells(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships);
}
