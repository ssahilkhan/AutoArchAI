package com.autoarchai.aqie.engine;

import com.autoarchai.aqie.dto.TechnicalDebtItemDto;
import com.autoarchai.avce.dto.ValidationReportDto;

import java.util.List;
import java.util.UUID;

public interface TechnicalDebtEngine {

    List<TechnicalDebtItemDto> estimateDebt(UUID projectId, ValidationReportDto validationReport);
}
