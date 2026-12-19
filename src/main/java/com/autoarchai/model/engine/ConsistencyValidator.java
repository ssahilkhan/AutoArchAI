package com.autoarchai.model.engine;

import com.autoarchai.model.dto.ValidationResult;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;

import java.util.List;

public interface ConsistencyValidator {

    ValidationResult validate(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships);
}
