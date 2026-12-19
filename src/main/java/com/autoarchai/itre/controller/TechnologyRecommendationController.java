package com.autoarchai.itre.controller;

import com.autoarchai.common.ApiResponse;
import com.autoarchai.itre.dto.*;
import com.autoarchai.itre.service.RecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Tag(name = "Technology Recommendations", description = "Intelligent Technology Recommendation Engine (ITRE)")
public class TechnologyRecommendationController {

    private final RecommendationService recommendationService;

    @PostMapping("/api/projects/{projectId}/technology-recommendations")
    @Operation(summary = "Generate technology recommendations", description = "Analyzes architecture model and generates explainable technology recommendations")
    public ResponseEntity<ApiResponse<List<TechnologyRecommendationDto>>> generateRecommendations(
            @PathVariable UUID projectId,
            @RequestBody TechnologyRecommendationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        List<TechnologyRecommendationDto> recs = recommendationService.generateRecommendations(projectId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Technology recommendations generated successfully", recs));
    }

    @GetMapping("/api/projects/{projectId}/technology-recommendations")
    @Operation(summary = "Get technology recommendations for a project")
    public ResponseEntity<ApiResponse<List<TechnologyRecommendationDto>>> getRecommendations(
            @PathVariable UUID projectId) {
        List<TechnologyRecommendationDto> recs = recommendationService.getRecommendations(projectId);
        return ResponseEntity.ok(ApiResponse.success(recs));
    }

    @GetMapping("/api/technology-recommendations/{id}")
    @Operation(summary = "Get a single technology recommendation")
    public ResponseEntity<ApiResponse<TechnologyRecommendationDto>> getRecommendationById(
            @PathVariable UUID id) {
        TechnologyRecommendationDto rec = recommendationService.getRecommendationById(id);
        return ResponseEntity.ok(ApiResponse.success(rec));
    }

    @GetMapping("/api/projects/{projectId}/technology-recommendations/history")
    @Operation(summary = "Get recommendation version history")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getHistory(
            @PathVariable UUID projectId) {
        List<Map<String, Object>> history = recommendationService.getHistory(projectId);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/api/projects/{projectId}/technology-recommendations/alternatives")
    @Operation(summary = "Get all alternatives for a project's recommendations")
    public ResponseEntity<ApiResponse<List<TechnologyAlternativeDto>>> getAlternatives(
            @PathVariable UUID projectId) {
        List<TechnologyAlternativeDto> alts = recommendationService.getAlternatives(projectId);
        return ResponseEntity.ok(ApiResponse.success(alts));
    }

    @GetMapping("/api/projects/{projectId}/technology-recommendations/compatibility")
    @Operation(summary = "Check compatibility of recommended technologies")
    public ResponseEntity<ApiResponse<CompatibilityCheckResultDto>> getCompatibility(
            @PathVariable UUID projectId) {
        CompatibilityCheckResultDto result = recommendationService.getCompatibility(projectId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/api/projects/{projectId}/technology-recommendations/summary")
    @Operation(summary = "Get recommendation summary with metrics")
    public ResponseEntity<ApiResponse<TechnologyRecommendationSummaryDto>> getSummary(
            @PathVariable UUID projectId) {
        TechnologyRecommendationSummaryDto summary = recommendationService.getSummary(projectId);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    @GetMapping("/api/projects/{projectId}/technology-recommendations/export")
    @Operation(summary = "Export recommendations in specified format")
    public ResponseEntity<ApiResponse<String>> exportRecommendations(
            @PathVariable UUID projectId,
            @RequestParam(defaultValue = "json") String format) {
        String exported;
        if ("markdown".equalsIgnoreCase(format) || "md".equalsIgnoreCase(format)) {
            exported = recommendationService.exportRecommendationsMarkdown(projectId);
        } else {
            exported = recommendationService.exportRecommendations(projectId, format);
        }
        return ResponseEntity.ok(ApiResponse.success(exported));
    }
}
