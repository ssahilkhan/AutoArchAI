package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.ValidationReportDto;
import com.autoarchai.model.entity.ArchitectureModel;
import java.util.List;
import java.util.UUID;

public interface ValidationEngine {
    ValidationReportDto validate(UUID projectId, UUID modelId);
    ValidationReportDto validateModel(ArchitectureModel model, List<com.autoarchai.model.entity.ArchitectureElement> elements, List<com.autoarchai.model.entity.ArchitectureRelationship> relationships);
}
