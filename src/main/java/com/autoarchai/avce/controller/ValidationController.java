package com.autoarchai.avce.controller;

import com.autoarchai.avce.dto.*;
import com.autoarchai.avce.entity.ReportFormat;
import com.autoarchai.avce.service.ValidationService;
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
@Tag(name = "Architecture Validation", description = "Architecture Validation & Compliance Engine (AVCE)")
public class ValidationController {

    private final ValidationService validationService;

    @PostMapping("/api/projects/{projectId}/validate")
    @Operation(summary = "Validate architecture model", description = "Runs full validation against the architecture model including compliance, smells, risks, coverage, and technology compatibility")
    public ResponseEntity<ApiResponse<ValidationReportDto>> validate(
            @PathVariable UUID projectId,
            @RequestParam UUID modelId) {
        ValidationReportDto report = validationService.validate(projectId, modelId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Validation completed successfully", report));
    }

    @GetMapping("/api/projects/{projectId}/validation")
    @Operation(summary = "Get latest validation report", description = "Retrieves the most recent validation report for a project")
    public ResponseEntity<ApiResponse<ValidationReportDto>> getLatestReport(
            @PathVariable UUID projectId) {
        ValidationReportDto report = validationService.getLatestReport(projectId);
        return ResponseEntity.ok(ApiResponse.success(report));
    }

    @GetMapping("/api/projects/{projectId}/validation/report")
    @Operation(summary = "Get validation report history", description = "Retrieves all validation reports for a project")
    public ResponseEntity<ApiResponse<List<ValidationReportDto>>> getReportHistory(
            @PathVariable UUID projectId) {
        List<ValidationReportDto> reports = validationService.getReportHistory(projectId);
        return ResponseEntity.ok(ApiResponse.success(reports));
    }

    @GetMapping("/api/projects/{projectId}/validation/risks")
    @Operation(summary = "Get risk assessments", description = "Retrieves risk assessments from the latest validation report")
    public ResponseEntity<ApiResponse<List<RiskAssessmentDto>>> getRisks(
            @PathVariable UUID projectId) {
        ValidationReportDto report = validationService.getLatestReport(projectId);
        return ResponseEntity.ok(ApiResponse.success(report.risks()));
    }

    @GetMapping("/api/projects/{projectId}/validation/compliance")
    @Operation(summary = "Get compliance scores", description = "Retrieves compliance scores from the latest validation report")
    public ResponseEntity<ApiResponse<List<ComplianceScoreDto>>> getCompliance(
            @PathVariable UUID projectId) {
        ValidationReportDto report = validationService.getLatestReport(projectId);
        return ResponseEntity.ok(ApiResponse.success(report.complianceScores()));
    }

    @GetMapping("/api/projects/{projectId}/validation/smells")
    @Operation(summary = "Get architecture smells", description = "Retrieves architecture smell detections from the latest validation report")
    public ResponseEntity<ApiResponse<List<ArchitectureSmellDto>>> getSmells(
            @PathVariable UUID projectId) {
        ValidationReportDto report = validationService.getLatestReport(projectId);
        return ResponseEntity.ok(ApiResponse.success(report.smells()));
    }

    @GetMapping("/api/projects/{projectId}/validation/coverage")
    @Operation(summary = "Get requirement coverage", description = "Retrieves requirement coverage analysis from the latest validation report")
    public ResponseEntity<ApiResponse<List<RequirementCoverageDto>>> getCoverage(
            @PathVariable UUID projectId) {
        ValidationReportDto report = validationService.getLatestReport(projectId);
        return ResponseEntity.ok(ApiResponse.success(report.coverage()));
    }

    @GetMapping("/api/projects/{projectId}/validation/export")
    @Operation(summary = "Export validation report", description = "Exports the validation report in the specified format")
    public ResponseEntity<ApiResponse<String>> exportReport(
            @PathVariable UUID projectId,
            @RequestParam(defaultValue = "JSON") ReportFormat format) {
        ValidationReportDto report = validationService.getLatestReport(projectId);
        String content = validationService.exportReport(report.id(), format);
        return ResponseEntity.ok(ApiResponse.success(content));
    }

    @GetMapping("/api/projects/{projectId}/validation/runs")
    @Operation(summary = "Get validation run history", description = "Retrieves all validation runs for a project")
    public ResponseEntity<ApiResponse<List<ValidationRunDto>>> getRunHistory(
            @PathVariable UUID projectId) {
        List<ValidationRunDto> runs = validationService.getRunHistory(projectId);
        return ResponseEntity.ok(ApiResponse.success(runs));
    }

    @GetMapping("/api/projects/{projectId}/validation/runs/latest")
    @Operation(summary = "Get latest validation run", description = "Retrieves the most recent validation run for a project")
    public ResponseEntity<ApiResponse<ValidationRunDto>> getLatestRun(
            @PathVariable UUID projectId) {
        ValidationRunDto run = validationService.getLatestRun(projectId);
        return ResponseEntity.ok(ApiResponse.success(run));
    }
}
