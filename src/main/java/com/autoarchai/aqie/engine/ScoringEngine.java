package com.autoarchai.aqie.engine;

import com.autoarchai.aqie.dto.QualityDimensionScoreDto;
import com.autoarchai.avce.dto.ValidationReportDto;
import com.autoarchai.model.dto.ArchitectureModelDto;

import java.util.List;
import java.util.UUID;

public interface ScoringEngine {

    List<QualityDimensionScoreDto> score(UUID projectId, ValidationReportDto validationReport, ArchitectureModelDto architectureModel);
}
