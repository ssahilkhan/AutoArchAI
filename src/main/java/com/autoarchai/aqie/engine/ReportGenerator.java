package com.autoarchai.aqie.engine;

import com.autoarchai.aqie.dto.*;

public interface ReportGenerator {

    String generateJson(QualityEvaluationDto evaluation);

    String generateYaml(QualityEvaluationDto evaluation);

    String generateMarkdown(QualityEvaluationDto evaluation);

    String generateHtml(QualityEvaluationDto evaluation);
}
