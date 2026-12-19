package com.autoarchai.aqie.engine;

import com.autoarchai.aqie.dto.QualityDimensionScoreDto;
import com.autoarchai.aqie.dto.QualityRecommendationDto;
import com.autoarchai.aqie.dto.TechnicalDebtItemDto;

import java.util.List;

public interface QualityRecommendationEngine {

    List<QualityRecommendationDto> generateRecommendations(
            List<QualityDimensionScoreDto> dimensionScores,
            List<TechnicalDebtItemDto> debtItems
    );
}
