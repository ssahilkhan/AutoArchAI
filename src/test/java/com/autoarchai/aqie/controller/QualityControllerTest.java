package com.autoarchai.aqie.controller;

import com.autoarchai.aqie.dto.*;
import com.autoarchai.aqie.entity.*;
import com.autoarchai.aqie.exception.QualityReportNotFoundException;
import com.autoarchai.aqie.service.QualityService;
import com.autoarchai.entity.AccountStatus;
import com.autoarchai.entity.Role;
import com.autoarchai.entity.User;
import com.autoarchai.security.CustomUserDetails;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(QualityController.class)
@AutoConfigureMockMvc(addFilters = false)
class QualityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private QualityService qualityService;

    private UUID projectId;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();

        User user = User.builder()
                .id(UUID.randomUUID())
                .email("test@test.com")
                .firstName("Test")
                .lastName("User")
                .password("password")
                .role(Role.ROLE_USER)
                .accountStatus(AccountStatus.ACTIVE)
                .build();
        CustomUserDetails userDetails = new CustomUserDetails(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));
    }

    private QualityEvaluationDto createSampleEvaluation() {
        return QualityEvaluationDto.builder()
                .id(UUID.randomUUID())
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(75.0)
                .totalDimensionsEvaluated(14)
                .totalRecommendations(3)
                .totalDebtItems(5)
                .executionTimeMs(1234L)
                .dimensionScores(List.of())
                .debtItems(List.of())
                .recommendations(List.of())
                .scoresByDimension(Map.of())
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void evaluate_returns201WithEvaluation() throws Exception {
        QualityEvaluationDto evaluation = createSampleEvaluation();

        when(qualityService.evaluate(eq(projectId), any())).thenReturn(evaluation);

        mockMvc.perform(post("/api/projects/{projectId}/quality", projectId)
                        .param("validationReportId", UUID.randomUUID().toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Quality evaluation completed successfully"))
                .andExpect(jsonPath("$.data.overallQualityScore").value(75.0))
                .andExpect(jsonPath("$.data.totalDimensionsEvaluated").value(14));
    }

    @Test
    void evaluate_withoutValidationReportId_returns201() throws Exception {
        QualityEvaluationDto evaluation = createSampleEvaluation();

        when(qualityService.evaluate(eq(projectId), eq(null))).thenReturn(evaluation);

        mockMvc.perform(post("/api/projects/{projectId}/quality", projectId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void getLatestEvaluation_returns200WithEvaluation() throws Exception {
        QualityEvaluationDto evaluation = createSampleEvaluation();

        when(qualityService.getLatestEvaluation(projectId)).thenReturn(evaluation);

        mockMvc.perform(get("/api/projects/{projectId}/quality", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.overallQualityScore").value(75.0));
    }

    @Test
    void getLatestEvaluation_notFound_returns404() throws Exception {
        when(qualityService.getLatestEvaluation(projectId))
                .thenThrow(new QualityReportNotFoundException("No evaluation found"));

        mockMvc.perform(get("/api/projects/{projectId}/quality", projectId))
                .andExpect(status().isNotFound());
    }

    @Test
    void getEvaluationHistory_returns200WithList() throws Exception {
        QualityEvaluationDto eval1 = createSampleEvaluation();
        QualityEvaluationDto eval2 = QualityEvaluationDto.builder()
                .id(UUID.randomUUID())
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(80.0)
                .totalDimensionsEvaluated(14)
                .totalRecommendations(2)
                .totalDebtItems(3)
                .executionTimeMs(900L)
                .dimensionScores(List.of())
                .debtItems(List.of())
                .recommendations(List.of())
                .scoresByDimension(Map.of())
                .createdAt(LocalDateTime.now().minusDays(1))
                .build();

        when(qualityService.getEvaluationHistory(projectId)).thenReturn(List.of(eval1, eval2));

        mockMvc.perform(get("/api/projects/{projectId}/quality/history", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    void getEvaluationHistory_empty_returns200WithEmptyList() throws Exception {
        when(qualityService.getEvaluationHistory(projectId)).thenReturn(List.of());

        mockMvc.perform(get("/api/projects/{projectId}/quality/history", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    void getReport_defaultFormat_returns200() throws Exception {
        when(qualityService.getReport(eq(projectId), eq(ReportFormat.JSON)))
                .thenReturn("{\"test\": true}");

        mockMvc.perform(get("/api/projects/{projectId}/quality/report", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value("{\"test\": true}"));
    }

    @Test
    void getReport_jsonFormat_returns200() throws Exception {
        when(qualityService.getReport(eq(projectId), eq(ReportFormat.JSON)))
                .thenReturn("{\"report\": \"data\"}");

        mockMvc.perform(get("/api/projects/{projectId}/quality/report", projectId)
                        .param("format", "JSON"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value("{\"report\": \"data\"}"));
    }

    @Test
    void getReport_yamlFormat_returns200() throws Exception {
        when(qualityService.getReport(eq(projectId), eq(ReportFormat.YAML)))
                .thenReturn("report: data");

        mockMvc.perform(get("/api/projects/{projectId}/quality/report", projectId)
                        .param("format", "YAML"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value("report: data"));
    }

    @Test
    void getReport_markdownFormat_returns200() throws Exception {
        when(qualityService.getReport(eq(projectId), eq(ReportFormat.MARKDOWN)))
                .thenReturn("# Quality Report");

        mockMvc.perform(get("/api/projects/{projectId}/quality/report", projectId)
                        .param("format", "MARKDOWN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value("# Quality Report"));
    }

    @Test
    void getReport_htmlFormat_returns200() throws Exception {
        when(qualityService.getReport(eq(projectId), eq(ReportFormat.HTML)))
                .thenReturn("<html></html>");

        mockMvc.perform(get("/api/projects/{projectId}/quality/report", projectId)
                        .param("format", "HTML"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value("<html></html>"));
    }

    @Test
    void getRecommendations_returns200WithList() throws Exception {
        QualityRecommendationDto rec = QualityRecommendationDto.builder()
                .title("Improve security")
                .description("Security score is low")
                .reason("Below threshold")
                .expectedImprovement(10.0)
                .affectedDimensions(List.of(QualityDimension.SECURITY))
                .priority(RecommendationPriority.HIGH)
                .supportingEvidence("Evidence here")
                .build();

        when(qualityService.getRecommendations(projectId)).thenReturn(List.of(rec));

        mockMvc.perform(get("/api/projects/{projectId}/quality/recommendations", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].title").value("Improve security"))
                .andExpect(jsonPath("$.data[0].priority").value("HIGH"));
    }

    @Test
    void getRecommendations_notFound_returns404() throws Exception {
        when(qualityService.getRecommendations(projectId))
                .thenThrow(new QualityReportNotFoundException("No evaluation found"));

        mockMvc.perform(get("/api/projects/{projectId}/quality/recommendations", projectId))
                .andExpect(status().isNotFound());
    }

    @Test
    void getMetrics_returns200WithMetrics() throws Exception {
        QualityMetricsDto metrics = QualityMetricsDto.builder()
                .totalEvaluations(10L)
                .totalExecutionTimeMs(5000L)
                .averageExecutionTimeMs(500.0)
                .totalDimensionsEvaluated(140L)
                .totalRecommendationsGenerated(30L)
                .totalDebtItemsFound(50L)
                .averageQualityScore(72.5)
                .evaluationsByStatus(Map.of(
                        EvaluationStatus.COMPLETED, 8L,
                        EvaluationStatus.FAILED, 2L
                ))
                .build();

        when(qualityService.getMetrics(projectId)).thenReturn(metrics);

        mockMvc.perform(get("/api/projects/{projectId}/quality/metrics", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalEvaluations").value(10))
                .andExpect(jsonPath("$.data.totalExecutionTimeMs").value(5000))
                .andExpect(jsonPath("$.data.averageExecutionTimeMs").value(500.0))
                .andExpect(jsonPath("$.data.averageQualityScore").value(72.5));
    }

    @Test
    void getMetrics_noEvaluations_returns200WithZeros() throws Exception {
        QualityMetricsDto metrics = QualityMetricsDto.builder()
                .totalEvaluations(0L)
                .totalExecutionTimeMs(0L)
                .averageExecutionTimeMs(0.0)
                .totalDimensionsEvaluated(0L)
                .totalRecommendationsGenerated(0L)
                .totalDebtItemsFound(0L)
                .averageQualityScore(0.0)
                .evaluationsByStatus(Map.of())
                .build();

        when(qualityService.getMetrics(projectId)).thenReturn(metrics);

        mockMvc.perform(get("/api/projects/{projectId}/quality/metrics", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalEvaluations").value(0));
    }
}
