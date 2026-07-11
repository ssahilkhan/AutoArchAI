package com.autoarchai.model.engine;

import com.autoarchai.decision.entity.ArchitectureDecision;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;

import java.util.List;
import java.util.UUID;

public interface ArchitectureModelBuilder {

    ArchitectureBuilder.BuildResult build(UUID projectId, List<ArchitectureDecision> decisions);
}
