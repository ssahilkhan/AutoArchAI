package com.autoarchai.aqie.service;

import com.autoarchai.aqie.config.QualityEngineProperties;
import com.autoarchai.aqie.dto.*;
import com.autoarchai.aqie.engine.*;
import com.autoarchai.aqie.entity.*;
import com.autoarchai.aqie.exception.QualityEvaluationException;
import com.autoarchai.aqie.exception.QualityReportNotFoundException;
import com.autoarchai.aqie.metrics.AqieMetrics;
import com.autoarchai.aqie.repository.*;
import com.autoarchai.avce.dto.ValidationReportDto;
import com.autoarchai.avce.service.ValidationService;
import com.autoarchai.model.dto.ArchitectureModelDto;
import com.autoarchai.model.service.ArchitectureService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QualityServiceTest {

    @Mock private ScoringEngine scoringEngine;
    @Mock private TechnicalDebtEngine technicalDebtEngine;
    @Mock private QualityRecommendationEngine recommendationEngine;
    @Mock private ReportGenerator reportGenerator;
    @Mock private ValidationService validationService;
    @Mock private ArchitectureService architectureService;
    @Mock private QualityEvaluationRepository evaluationRepository;
    @Mock private QualityDimensionScoreRepository dimensionScoreRepository;
    @Mock private QualityDebtItemRepository debtItemRepository;
    @Mock private QualityRecommendationRepository recommendationRepository;
    @Mock private QualityReportRepository qualityReportRepository;
    @Mock private AqieMetrics aqieMetrics;
    @Mock private QualityEngineProperties properties;

    @InjectMocks
    private QualityService qualityService;

    private UUID projectId;
    private UUID validationReportId;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        validationReportId = UUID.randomUUID();
    }

    @Test
    void evaluate_happyPath_returnsCompletedEvaluation() {
        ValidationReportDto report = ValidationReportDto.builder()
                .findings(List.of())
                .smells(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        ArchitectureModelDto model = ArchitectureModelDto.builder()
                .modelName("Test Model")
                .elementCount(5)
                .relationshipCount(3)
                .build();

        QualityDimensionScoreDto dimScore = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.SECURITY)
                .rawScore(75.0)
                .weightedScore(75.0)
                .weight(1.0)
                .build();

        TechnicalDebtItemDto debtItem = TechnicalDebtItemDto.builder()
                .debtCategory(DebtCategory.ARCHITECTURE)
                .title("Test debt")
                .severity(DebtSeverity.MEDIUM)
                .impact(5.0)
                .estimatedEffortHours(8.0)
                .priority(RecommendationPriority.MEDIUM)
                .build();

        QualityRecommendationDto recommendation = QualityRecommendationDto.builder()
                .title("Improve security")
                .description("Security score is low")
                .reason("Below threshold")
                .expectedImprovement(10.0)
                .affectedDimensions(List.of(QualityDimension.SECURITY))
                .priority(RecommendationPriority.HIGH)
                .build();

        QualityEvaluation savedEvaluation = QualityEvaluation.builder()
                .id(UUID.randomUUID())
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.RUNNING)
                .build();

        QualityEvaluation completedEvaluation = QualityEvaluation.builder()
                .id(savedEvaluation.getId())
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(75.0)
                .totalDimensionsEvaluated(1)
                .totalRecommendations(1)
                .totalDebtItems(1)
                .executionTimeMs(100L)
                .createdAt(LocalDateTime.now())
                .build();

        when(validationService.getLatestReport(projectId)).thenReturn(report);
        when(architectureService.getModel(projectId)).thenReturn(model);
        when(scoringEngine.score(eq(projectId), eq(report), eq(model))).thenReturn(List.of(dimScore));
        when(technicalDebtEngine.estimateDebt(eq(projectId), eq(report))).thenReturn(List.of(debtItem));
        when(recommendationEngine.generateRecommendations(any(), any())).thenReturn(List.of(recommendation));
        when(evaluationRepository.save(any(QualityEvaluation.class)))
                .thenAnswer(invocation -> {
                    QualityEvaluation arg = invocation.getArgument(0);
                    if (arg.getEvaluationStatus() == EvaluationStatus.RUNNING) {
                        return savedEvaluation;
                    }
                    return completedEvaluation;
                });
        when(dimensionScoreRepository.findByEvaluationIdOrderByCreatedAtDesc(any())).thenReturn(List.of());
        when(debtItemRepository.findByEvaluationIdOrderByCreatedAtDesc(any())).thenReturn(List.of());
        when(recommendationRepository.findByEvaluationIdOrderByCreatedAtDesc(any())).thenReturn(List.of());

        QualityEvaluationDto result = qualityService.evaluate(projectId, validationReportId);

        assertThat(result).isNotNull();
        verify(aqieMetrics).recordEvaluation(1, 1, 1);
        verify(aqieMetrics).recordExecution(anyLong());
    }

    @Test
    void evaluate_withMissingArchitectureModel_continuesWithNullModel() {
        ValidationReportDto report = ValidationReportDto.builder()
                .findings(List.of())
                .smells(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        when(validationService.getLatestReport(projectId)).thenReturn(report);
        when(architectureService.getModel(projectId)).thenThrow(new RuntimeException("No model found"));
        when(scoringEngine.score(eq(projectId), eq(report), isNull())).thenReturn(List.of());
        when(technicalDebtEngine.estimateDebt(eq(projectId), eq(report))).thenReturn(List.of());
        when(recommendationEngine.generateRecommendations(any(), any())).thenReturn(List.of());

        QualityEvaluation savedEvaluation = QualityEvaluation.builder()
                .id(UUID.randomUUID())
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.RUNNING)
                .build();

        QualityEvaluation completedEvaluation = QualityEvaluation.builder()
                .id(savedEvaluation.getId())
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(0.0)
                .totalDimensionsEvaluated(0)
                .totalRecommendations(0)
                .totalDebtItems(0)
                .executionTimeMs(100L)
                .createdAt(LocalDateTime.now())
                .build();

        when(evaluationRepository.save(any(QualityEvaluation.class)))
                .thenAnswer(invocation -> {
                    QualityEvaluation arg = invocation.getArgument(0);
                    if (arg.getEvaluationStatus() == EvaluationStatus.RUNNING) {
                        return savedEvaluation;
                    }
                    return completedEvaluation;
                });
        when(dimensionScoreRepository.findByEvaluationIdOrderByCreatedAtDesc(any())).thenReturn(List.of());
        when(debtItemRepository.findByEvaluationIdOrderByCreatedAtDesc(any())).thenReturn(List.of());
        when(recommendationRepository.findByEvaluationIdOrderByCreatedAtDesc(any())).thenReturn(List.of());

        QualityEvaluationDto result = qualityService.evaluate(projectId, validationReportId);

        assertThat(result).isNotNull();
        verify(scoringEngine).score(eq(projectId), eq(report), isNull());
    }

    @Test
    void evaluate_failureHandling_savesFailedEvaluationAndThrows() {
        when(validationService.getLatestReport(projectId))
                .thenThrow(new RuntimeException("Validation service unavailable"));

        QualityEvaluation savedEvaluation = QualityEvaluation.builder()
                .id(UUID.randomUUID())
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.RUNNING)
                .build();

        when(evaluationRepository.save(any(QualityEvaluation.class))).thenReturn(savedEvaluation);

        assertThatThrownBy(() -> qualityService.evaluate(projectId, validationReportId))
                .isInstanceOf(QualityEvaluationException.class);

        verify(evaluationRepository).save(argThat(e ->
                e.getEvaluationStatus() == EvaluationStatus.FAILED));
        verify(aqieMetrics).recordFailure();
    }

    @Test
    void getLatestEvaluation_found_returnsEvaluation() {
        UUID evalId = UUID.randomUUID();
        QualityEvaluation evaluation = QualityEvaluation.builder()
                .id(evalId)
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(80.0)
                .totalDimensionsEvaluated(14)
                .totalRecommendations(3)
                .totalDebtItems(5)
                .executionTimeMs(200L)
                .createdAt(LocalDateTime.now())
                .build();

        when(evaluationRepository.findLatestByProjectId(projectId)).thenReturn(evaluation);
        when(dimensionScoreRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(debtItemRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(recommendationRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());

        QualityEvaluationDto result = qualityService.getLatestEvaluation(projectId);

        assertThat(result).isNotNull();
        assertThat(result.evaluationStatus()).isEqualTo(EvaluationStatus.COMPLETED);
        assertThat(result.overallQualityScore()).isEqualTo(80.0);
    }

    @Test
    void getLatestEvaluation_notFound_throwsException() {
        when(evaluationRepository.findLatestByProjectId(projectId)).thenReturn(null);

        assertThatThrownBy(() -> qualityService.getLatestEvaluation(projectId))
                .isInstanceOf(QualityReportNotFoundException.class);
    }

    @Test
    void getEvaluationHistory_returnsEvaluations() {
        QualityEvaluation eval1 = QualityEvaluation.builder()
                .id(UUID.randomUUID())
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(80.0)
                .createdAt(LocalDateTime.now())
                .build();

        QualityEvaluation eval2 = QualityEvaluation.builder()
                .id(UUID.randomUUID())
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(75.0)
                .createdAt(LocalDateTime.now().minusDays(1))
                .build();

        when(evaluationRepository.findByProjectIdOrderByCreatedAtDesc(projectId))
                .thenReturn(List.of(eval1, eval2));
        when(dimensionScoreRepository.findByEvaluationIdOrderByCreatedAtDesc(any())).thenReturn(List.of());
        when(debtItemRepository.findByEvaluationIdOrderByCreatedAtDesc(any())).thenReturn(List.of());
        when(recommendationRepository.findByEvaluationIdOrderByCreatedAtDesc(any())).thenReturn(List.of());

        List<QualityEvaluationDto> result = qualityService.getEvaluationHistory(projectId);

        assertThat(result).hasSize(2);
    }

    @Test
    void getReport_jsonFormat_generatesJsonReport() {
        UUID evalId = UUID.randomUUID();
        QualityEvaluation evaluation = QualityEvaluation.builder()
                .id(evalId)
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(80.0)
                .totalDimensionsEvaluated(14)
                .totalRecommendations(3)
                .totalDebtItems(5)
                .executionTimeMs(200L)
                .createdAt(LocalDateTime.now())
                .build();

        QualityEvaluationDto evalDto = QualityEvaluationDto.builder()
                .id(evalId)
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(80.0)
                .build();

        when(evaluationRepository.findLatestByProjectId(projectId)).thenReturn(evaluation);
        when(dimensionScoreRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(debtItemRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(recommendationRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(reportGenerator.generateJson(any())).thenReturn("{\"test\": true}");

        String result = qualityService.getReport(projectId, ReportFormat.JSON);

        assertThat(result).isEqualTo("{\"test\": true}");
        verify(qualityReportRepository).save(any(QualityReport.class));
        verify(aqieMetrics).recordReportGenerated();
    }

    @Test
    void getReport_yamlFormat_generatesYamlReport() {
        UUID evalId = UUID.randomUUID();
        QualityEvaluation evaluation = QualityEvaluation.builder()
                .id(evalId)
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(80.0)
                .totalDimensionsEvaluated(14)
                .totalRecommendations(3)
                .totalDebtItems(5)
                .executionTimeMs(200L)
                .createdAt(LocalDateTime.now())
                .build();

        when(evaluationRepository.findLatestByProjectId(projectId)).thenReturn(evaluation);
        when(dimensionScoreRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(debtItemRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(recommendationRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(reportGenerator.generateYaml(any())).thenReturn("test: true");

        String result = qualityService.getReport(projectId, ReportFormat.YAML);

        assertThat(result).isEqualTo("test: true");
    }

    @Test
    void getReport_markdownFormat_generatesMarkdownReport() {
        UUID evalId = UUID.randomUUID();
        QualityEvaluation evaluation = QualityEvaluation.builder()
                .id(evalId)
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(80.0)
                .totalDimensionsEvaluated(14)
                .totalRecommendations(3)
                .totalDebtItems(5)
                .executionTimeMs(200L)
                .createdAt(LocalDateTime.now())
                .build();

        when(evaluationRepository.findLatestByProjectId(projectId)).thenReturn(evaluation);
        when(dimensionScoreRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(debtItemRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(recommendationRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(reportGenerator.generateMarkdown(any())).thenReturn("# Report");

        String result = qualityService.getReport(projectId, ReportFormat.MARKDOWN);

        assertThat(result).isEqualTo("# Report");
    }

    @Test
    void getReport_htmlFormat_generatesHtmlReport() {
        UUID evalId = UUID.randomUUID();
        QualityEvaluation evaluation = QualityEvaluation.builder()
                .id(evalId)
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(80.0)
                .totalDimensionsEvaluated(14)
                .totalRecommendations(3)
                .totalDebtItems(5)
                .executionTimeMs(200L)
                .createdAt(LocalDateTime.now())
                .build();

        when(evaluationRepository.findLatestByProjectId(projectId)).thenReturn(evaluation);
        when(dimensionScoreRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(debtItemRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(recommendationRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(reportGenerator.generateHtml(any())).thenReturn("<html></html>");

        String result = qualityService.getReport(projectId, ReportFormat.HTML);

        assertThat(result).isEqualTo("<html></html>");
    }

    @Test
    void getRecommendations_found_returnsList() {
        UUID evalId = UUID.randomUUID();
        QualityEvaluation evaluation = QualityEvaluation.builder()
                .id(evalId)
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .createdAt(LocalDateTime.now())
                .build();

        QualityRecommendation rec = QualityRecommendation.builder()
                .id(UUID.randomUUID())
                .evaluationId(evalId)
                .title("Improve security")
                .description("Security is low")
                .reason("Below threshold")
                .expectedImprovement(10.0)
                .affectedDimensions("SECURITY")
                .priority(RecommendationPriority.HIGH)
                .build();

        when(evaluationRepository.findLatestByProjectId(projectId)).thenReturn(evaluation);
        when(recommendationRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId))
                .thenReturn(List.of(rec));

        List<QualityRecommendationDto> result = qualityService.getRecommendations(projectId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).title()).isEqualTo("Improve security");
    }

    @Test
    void getRecommendations_notFound_throwsException() {
        when(evaluationRepository.findLatestByProjectId(projectId)).thenReturn(null);

        assertThatThrownBy(() -> qualityService.getRecommendations(projectId))
                .isInstanceOf(QualityReportNotFoundException.class);
    }

    @Test
    void getMetrics_returnsAggregatedMetrics() {
        QualityEvaluation eval1 = QualityEvaluation.builder()
                .id(UUID.randomUUID())
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(80.0)
                .totalDimensionsEvaluated(14)
                .totalRecommendations(3)
                .totalDebtItems(5)
                .executionTimeMs(200L)
                .createdAt(LocalDateTime.now())
                .build();

        QualityEvaluation eval2 = QualityEvaluation.builder()
                .id(UUID.randomUUID())
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.FAILED)
                .overallQualityScore(0.0)
                .totalDimensionsEvaluated(0)
                .totalRecommendations(0)
                .totalDebtItems(0)
                .executionTimeMs(50L)
                .createdAt(LocalDateTime.now().minusDays(1))
                .build();

        when(evaluationRepository.findByProjectIdOrderByCreatedAtDesc(projectId))
                .thenReturn(List.of(eval1, eval2));

        QualityMetricsDto metrics = qualityService.getMetrics(projectId);

        assertThat(metrics.totalEvaluations()).isEqualTo(2);
        assertThat(metrics.totalExecutionTimeMs()).isEqualTo(250L);
        assertThat(metrics.averageExecutionTimeMs()).isEqualTo(125.0);
        assertThat(metrics.totalDimensionsEvaluated()).isEqualTo(14);
        assertThat(metrics.totalRecommendationsGenerated()).isEqualTo(3);
        assertThat(metrics.totalDebtItemsFound()).isEqualTo(5);
        assertThat(metrics.averageQualityScore()).isEqualTo(80.0);
        assertThat(metrics.evaluationsByStatus()).containsEntry(EvaluationStatus.COMPLETED, 1L);
        assertThat(metrics.evaluationsByStatus()).containsEntry(EvaluationStatus.FAILED, 1L);
    }

    @Test
    void getMetrics_noEvaluations_returnsZeroMetrics() {
        when(evaluationRepository.findByProjectIdOrderByCreatedAtDesc(projectId))
                .thenReturn(List.of());

        QualityMetricsDto metrics = qualityService.getMetrics(projectId);

        assertThat(metrics.totalEvaluations()).isEqualTo(0L);
        assertThat(metrics.totalExecutionTimeMs()).isEqualTo(0L);
        assertThat(metrics.averageExecutionTimeMs()).isEqualTo(0.0);
        assertThat(metrics.averageQualityScore()).isEqualTo(0.0);
    }

    @Test
    void evaluate_savesDimensionScores() {
        ValidationReportDto report = ValidationReportDto.builder()
                .findings(List.of())
                .smells(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        QualityDimensionScoreDto dimScore = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.SECURITY)
                .rawScore(75.0)
                .weightedScore(75.0)
                .weight(1.0)
                .evidence("Good")
                .confidence(0.8)
                .build();

        QualityEvaluation savedEval = QualityEvaluation.builder()
                .id(UUID.randomUUID())
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.RUNNING)
                .build();

        QualityEvaluation completedEval = QualityEvaluation.builder()
                .id(savedEval.getId())
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(75.0)
                .totalDimensionsEvaluated(1)
                .totalRecommendations(0)
                .totalDebtItems(0)
                .executionTimeMs(100L)
                .createdAt(LocalDateTime.now())
                .build();

        when(validationService.getLatestReport(projectId)).thenReturn(report);
        when(scoringEngine.score(eq(projectId), eq(report), isNull())).thenReturn(List.of(dimScore));
        when(technicalDebtEngine.estimateDebt(eq(projectId), eq(report))).thenReturn(List.of());
        when(recommendationEngine.generateRecommendations(any(), any())).thenReturn(List.of());
        when(evaluationRepository.save(any(QualityEvaluation.class)))
                .thenAnswer(invocation -> {
                    QualityEvaluation arg = invocation.getArgument(0);
                    if (arg.getEvaluationStatus() == EvaluationStatus.RUNNING) {
                        return savedEval;
                    }
                    return completedEval;
                });
        when(dimensionScoreRepository.findByEvaluationIdOrderByCreatedAtDesc(any())).thenReturn(List.of());
        when(debtItemRepository.findByEvaluationIdOrderByCreatedAtDesc(any())).thenReturn(List.of());
        when(recommendationRepository.findByEvaluationIdOrderByCreatedAtDesc(any())).thenReturn(List.of());

        qualityService.evaluate(projectId, validationReportId);

        verify(dimensionScoreRepository).save(argThat(entity ->
                entity.getDimension() == QualityDimension.SECURITY &&
                entity.getRawScore() == 75.0));
    }

    @Test
    void getReport_savesReportEntity() {
        UUID evalId = UUID.randomUUID();
        QualityEvaluation evaluation = QualityEvaluation.builder()
                .id(evalId)
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(80.0)
                .totalDimensionsEvaluated(14)
                .totalRecommendations(3)
                .totalDebtItems(5)
                .executionTimeMs(200L)
                .createdAt(LocalDateTime.now())
                .build();

        when(evaluationRepository.findLatestByProjectId(projectId)).thenReturn(evaluation);
        when(dimensionScoreRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(debtItemRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(recommendationRepository.findByEvaluationIdOrderByCreatedAtDesc(evalId)).thenReturn(List.of());
        when(reportGenerator.generateJson(any())).thenReturn("{}");

        qualityService.getReport(projectId, ReportFormat.JSON);

        verify(qualityReportRepository).save(argThat(report ->
                report.getReportFormat() == ReportFormat.JSON &&
                report.getProjectId().equals(projectId) &&
                report.getReportContent().equals("{}")));
    }
}
