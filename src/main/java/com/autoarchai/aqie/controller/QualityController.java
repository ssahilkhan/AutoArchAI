package com.autoarchai.aqie.controller;

import com.autoarchai.aqie.dto.*;
import com.autoarchai.aqie.entity.ReportFormat;
import com.autoarchai.aqie.service.QualityService;
import com.autoarchai.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Tag(name = "Architecture Quality Intelligence", description = "Architecture Quality Intelligence Engine (AQIE)")
public class QualityController {

    private final QualityService qualityService;

    @PostMapping("/api/projects/{projectId}/quality")
    @Operation(summary = "Evaluate architecture quality", description = "Runs a comprehensive quality evaluation across 14 dimensions using validation report data")
    public ResponseEntity<ApiResponse<QualityEvaluationDto>> evaluate(
            @PathVariable UUID projectId,
            @RequestParam(required = false) UUID validationReportId) {
        QualityEvaluationDto evaluation = qualityService.evaluate(projectId, validationReportId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Quality evaluation completed successfully", evaluation));
    }

    @GetMapping("/api/projects/{projectId}/quality")
    @Operation(summary = "Get latest quality evaluation", description = "Retrieves the most recent quality evaluation for a project")
    public ResponseEntity<ApiResponse<QualityEvaluationDto>> getLatestEvaluation(
            @PathVariable UUID projectId) {
        QualityEvaluationDto evaluation = qualityService.getLatestEvaluation(projectId);
        return ResponseEntity.ok(ApiResponse.success(evaluation));
    }

    @GetMapping("/api/projects/{projectId}/quality/history")
    @Operation(summary = "Get quality evaluation history", description = "Retrieves all quality evaluations for a project, ordered by most recent first")
    public ResponseEntity<ApiResponse<List<QualityEvaluationDto>>> getEvaluationHistory(
            @PathVariable UUID projectId) {
        List<QualityEvaluationDto> evaluations = qualityService.getEvaluationHistory(projectId);
        return ResponseEntity.ok(ApiResponse.success(evaluations));
    }

    @GetMapping("/api/projects/{projectId}/quality/report")
    @Operation(summary = "Get quality report", description = "Generates a quality report in the specified format (JSON, YAML, MARKDOWN, HTML)")
    public ResponseEntity<ApiResponse<String>> getReport(
            @PathVariable UUID projectId,
            @RequestParam(defaultValue = "JSON") ReportFormat format) {
        String content = qualityService.getReport(projectId, format);
        return ResponseEntity.ok(ApiResponse.success(content));
    }

    @GetMapping("/api/projects/{projectId}/quality/recommendations")
    @Operation(summary = "Get quality recommendations", description = "Retrieves improvement recommendations from the latest quality evaluation")
    public ResponseEntity<ApiResponse<List<QualityRecommendationDto>>> getRecommendations(
            @PathVariable UUID projectId) {
        List<QualityRecommendationDto> recommendations = qualityService.getRecommendations(projectId);
        return ResponseEntity.ok(ApiResponse.success(recommendations));
    }

    @GetMapping("/api/projects/{projectId}/quality/metrics")
    @Operation(summary = "Get quality metrics", description = "Retrieves aggregated quality metrics for the project")
    public ResponseEntity<ApiResponse<QualityMetricsDto>> getMetrics(
            @PathVariable UUID projectId) {
        QualityMetricsDto metrics = qualityService.getMetrics(projectId);
        return ResponseEntity.ok(ApiResponse.success(metrics));
    }
}
