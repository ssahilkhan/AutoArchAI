package com.autoarchai.aqie.engine;

import com.autoarchai.aqie.dto.*;
import com.autoarchai.aqie.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DefaultReportGeneratorTest {

    private DefaultReportGenerator reportGenerator;
    private QualityEvaluationDto sampleEvaluation;

    @BeforeEach
    void setUp() {
        reportGenerator = new DefaultReportGenerator();

        QualityDimensionScoreDto dimScore = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.SECURITY)
                .rawScore(75.0)
                .weightedScore(75.0)
                .weight(1.0)
                .evidence("Good security posture")
                .confidence(0.85)
                .build();

        TechnicalDebtItemDto debtItem = TechnicalDebtItemDto.builder()
                .debtCategory(DebtCategory.ARCHITECTURE)
                .title("Circular dependency")
                .description("Circular dependency between modules")
                .severity(DebtSeverity.HIGH)
                .impact(7.0)
                .estimatedEffortHours(20.0)
                .priority(RecommendationPriority.HIGH)
                .affectedComponents(List.of("ModuleA", "ModuleB"))
                .build();

        QualityRecommendationDto recommendation = QualityRecommendationDto.builder()
                .title("Resolve circular dependency")
                .description("Refactor to break circular dependency")
                .reason("Circular dependencies make testing difficult")
                .expectedImprovement(15.0)
                .affectedDimensions(List.of(QualityDimension.COUPLING, QualityDimension.TESTABILITY))
                .priority(RecommendationPriority.HIGH)
                .supportingEvidence("ModuleA -> ModuleB -> ModuleA")
                .build();

        sampleEvaluation = QualityEvaluationDto.builder()
                .id(UUID.randomUUID())
                .projectId(UUID.randomUUID())
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(72.5)
                .totalDimensionsEvaluated(14)
                .totalRecommendations(1)
                .totalDebtItems(1)
                .executionTimeMs(1234L)
                .dimensionScores(List.of(dimScore))
                .debtItems(List.of(debtItem))
                .recommendations(List.of(recommendation))
                .scoresByDimension(Map.of(QualityDimension.SECURITY, 75.0))
                .build();
    }

    @Test
    void generateJson_returnsValidJson() {
        String json = reportGenerator.generateJson(sampleEvaluation);

        assertThat(json).isNotEmpty();
        assertThat(json).contains("\"projectId\"");
        assertThat(json).contains("\"evaluationStatus\"");
        assertThat(json).contains("\"overallQualityScore\"");
        assertThat(json).contains("\"dimensionScores\"");
        assertThat(json).contains("SECURITY");
    }

    @Test
    void generateJson_withEmptyEvaluation_returnsValidJson() {
        QualityEvaluationDto empty = QualityEvaluationDto.builder()
                .id(UUID.randomUUID())
                .projectId(UUID.randomUUID())
                .evaluationStatus(EvaluationStatus.RUNNING)
                .overallQualityScore(0.0)
                .totalDimensionsEvaluated(0)
                .totalRecommendations(0)
                .totalDebtItems(0)
                .executionTimeMs(0L)
                .build();

        String json = reportGenerator.generateJson(empty);

        assertThat(json).isNotEmpty();
        assertThat(json).contains("\"projectId\"");
    }

    @Test
    void generateYaml_returnsValidYaml() {
        String yaml = reportGenerator.generateYaml(sampleEvaluation);

        assertThat(yaml).isNotEmpty();
        assertThat(yaml).contains("projectId:");
        assertThat(yaml).contains("evaluationStatus:");
        assertThat(yaml).contains("overallQualityScore:");
    }

    @Test
    void generateYaml_withEmptyEvaluation_returnsValidYaml() {
        QualityEvaluationDto empty = QualityEvaluationDto.builder()
                .id(UUID.randomUUID())
                .projectId(UUID.randomUUID())
                .evaluationStatus(EvaluationStatus.RUNNING)
                .overallQualityScore(0.0)
                .totalDimensionsEvaluated(0)
                .totalRecommendations(0)
                .totalDebtItems(0)
                .executionTimeMs(0L)
                .build();

        String yaml = reportGenerator.generateYaml(empty);

        assertThat(yaml).isNotEmpty();
        assertThat(yaml).contains("projectId:");
    }

    @Test
    void generateMarkdown_containsHeader() {
        String md = reportGenerator.generateMarkdown(sampleEvaluation);

        assertThat(md).contains("# Architecture Quality Intelligence Report");
        assertThat(md).contains("## Executive Summary");
    }

    @Test
    void generateMarkdown_containsSummaryTable() {
        String md = reportGenerator.generateMarkdown(sampleEvaluation);

        assertThat(md).contains("| Metric | Value |");
        assertThat(md).contains("Project ID");
        assertThat(md).contains("Overall Quality Score");
        assertThat(md).contains("Dimensions Evaluated");
        assertThat(md).contains("Recommendations");
        assertThat(md).contains("Technical Debt Items");
        assertThat(md).contains("Execution Time");
    }

    @Test
    void generateMarkdown_containsQualityScoresSection() {
        String md = reportGenerator.generateMarkdown(sampleEvaluation);

        assertThat(md).contains("## Quality Scores");
        assertThat(md).contains("| Dimension | Raw Score | Weighted Score | Weight | Confidence |");
        assertThat(md).contains("SECURITY");
    }

    @Test
    void generateMarkdown_containsRecommendationsSection() {
        String md = reportGenerator.generateMarkdown(sampleEvaluation);

        assertThat(md).contains("## Recommendations");
        assertThat(md).contains("Resolve circular dependency");
        assertThat(md).contains("Priority");
        assertThat(md).contains("Expected Improvement");
    }

    @Test
    void generateMarkdown_containsTechnicalDebtSection() {
        String md = reportGenerator.generateMarkdown(sampleEvaluation);

        assertThat(md).contains("## Technical Debt");
        assertThat(md).contains("| Category | Title | Severity | Impact | Effort (hrs) | Priority |");
        assertThat(md).contains("Circular dependency");
    }

    @Test
    void generateMarkdown_withEmptyEvaluation_noSectionsBeyondSummary() {
        QualityEvaluationDto empty = QualityEvaluationDto.builder()
                .id(UUID.randomUUID())
                .projectId(UUID.randomUUID())
                .evaluationStatus(EvaluationStatus.RUNNING)
                .overallQualityScore(0.0)
                .totalDimensionsEvaluated(0)
                .totalRecommendations(0)
                .totalDebtItems(0)
                .executionTimeMs(0L)
                .build();

        String md = reportGenerator.generateMarkdown(empty);

        assertThat(md).contains("# Architecture Quality Intelligence Report");
        assertThat(md).doesNotContain("## Quality Scores");
        assertThat(md).doesNotContain("## Recommendations");
        assertThat(md).doesNotContain("## Technical Debt");
    }

    @Test
    void generateHtml_containsDoctypeAndHead() {
        String html = reportGenerator.generateHtml(sampleEvaluation);

        assertThat(html).contains("<!DOCTYPE html>");
        assertThat(html).contains("<html>");
        assertThat(html).contains("<head>");
        assertThat(html).contains("<title>AQIE Report</title>");
    }

    @Test
    void generateHtml_containsExecutiveSummaryTable() {
        String html = reportGenerator.generateHtml(sampleEvaluation);

        assertThat(html).contains("<h2>Executive Summary</h2>");
        assertThat(html).contains("Project ID");
        assertThat(html).contains("Overall Quality Score");
        assertThat(html).contains("Dimensions Evaluated");
        assertThat(html).contains("Recommendations");
        assertThat(html).contains("Technical Debt Items");
    }

    @Test
    void generateHtml_containsQualityScoresSection() {
        String html = reportGenerator.generateHtml(sampleEvaluation);

        assertThat(html).contains("<h2>Quality Scores</h2>");
        assertThat(html).contains("SECURITY");
        assertThat(html).contains("score-good");
    }

    @Test
    void generateHtml_containsRecommendationsSection() {
        String html = reportGenerator.generateHtml(sampleEvaluation);

        assertThat(html).contains("<h2>Recommendations</h2>");
        assertThat(html).contains("Resolve circular dependency");
    }

    @Test
    void generateHtml_containsTechnicalDebtSection() {
        String html = reportGenerator.generateHtml(sampleEvaluation);

        assertThat(html).contains("<h2>Technical Debt</h2>");
        assertThat(html).contains("Circular dependency");
        assertThat(html).contains("high");
    }

    @Test
    void generateHtml_containsStyles() {
        String html = reportGenerator.generateHtml(sampleEvaluation);

        assertThat(html).contains("<style>");
        assertThat(html).contains("score-good");
        assertThat(html).contains("score-warn");
        assertThat(html).contains("score-bad");
        assertThat(html).contains(".critical");
    }

    @Test
    void generateHtml_withEmptyEvaluation_noSectionsBeyondSummary() {
        QualityEvaluationDto empty = QualityEvaluationDto.builder()
                .id(UUID.randomUUID())
                .projectId(UUID.randomUUID())
                .evaluationStatus(EvaluationStatus.RUNNING)
                .overallQualityScore(0.0)
                .totalDimensionsEvaluated(0)
                .totalRecommendations(0)
                .totalDebtItems(0)
                .executionTimeMs(0L)
                .build();

        String html = reportGenerator.generateHtml(empty);

        assertThat(html).contains("<h2>Executive Summary</h2>");
        assertThat(html).doesNotContain("<h2>Quality Scores</h2>");
        assertThat(html).doesNotContain("<h2>Recommendations</h2>");
        assertThat(html).doesNotContain("<h2>Technical Debt</h2>");
    }

    @Test
    void generateHtml_closesProperly() {
        String html = reportGenerator.generateHtml(sampleEvaluation);

        assertThat(html).contains("</body>");
        assertThat(html).contains("</html>");
    }

    @Test
    void generateMarkdown_formatDimensionScores() {
        String md = reportGenerator.generateMarkdown(sampleEvaluation);

        assertThat(md).contains("75.0");
        assertThat(md).contains("85%");
    }

    @Test
    void generateHtml_appliesScoreClassCorrectly() {
        QualityDimensionScoreDto goodScore = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.RELIABILITY)
                .rawScore(80.0)
                .weightedScore(80.0)
                .weight(1.0)
                .confidence(0.9)
                .build();

        QualityDimensionScoreDto warnScore = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.SCALABILITY)
                .rawScore(50.0)
                .weightedScore(50.0)
                .weight(1.0)
                .confidence(0.7)
                .build();

        QualityDimensionScoreDto badScore = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.COMPLEXITY)
                .rawScore(20.0)
                .weightedScore(20.0)
                .weight(1.0)
                .confidence(0.6)
                .build();

        QualityEvaluationDto evaluation = QualityEvaluationDto.builder()
                .id(UUID.randomUUID())
                .projectId(UUID.randomUUID())
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(50.0)
                .totalDimensionsEvaluated(3)
                .totalRecommendations(0)
                .totalDebtItems(0)
                .executionTimeMs(100L)
                .dimensionScores(List.of(goodScore, warnScore, badScore))
                .build();

        String html = reportGenerator.generateHtml(evaluation);

        assertThat(html).contains("score-good");
        assertThat(html).contains("score-warn");
        assertThat(html).contains("score-bad");
    }

    @Test
    void generateJson_preservesAllFields() {
        String json = reportGenerator.generateJson(sampleEvaluation);

        assertThat(json).contains("\"totalDimensionsEvaluated\" : 14");
        assertThat(json).contains("\"totalRecommendations\" : 1");
        assertThat(json).contains("\"totalDebtItems\" : 1");
        assertThat(json).contains("\"executionTimeMs\" : 1234");
    }
}
