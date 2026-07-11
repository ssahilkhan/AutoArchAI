package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.TechnologyCompatibilityDto;
import com.autoarchai.itre.entity.TechnologyRecommendation;
import java.util.List;

public interface TechnologyValidator {
    List<TechnologyCompatibilityDto> validateTechnologies(List<TechnologyRecommendation> recommendations);
}
