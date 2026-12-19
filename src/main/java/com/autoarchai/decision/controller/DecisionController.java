package com.autoarchai.decision.controller;

import com.autoarchai.common.ApiResponse;
import com.autoarchai.decision.dto.*;
import com.autoarchai.decision.service.DecisionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/decisions")
@RequiredArgsConstructor
@Tag(name = "Architecture Decisions", description = "Enterprise Software Architecture Decision Engine (ESADE)")
public class DecisionController {

    private final DecisionService decisionService;

    @PostMapping
    @Operation(summary = "Generate architecture decisions", description = "Evaluates requirements, rules, and AI observations to produce architecture decisions")
    public ResponseEntity<ApiResponse<List<ArchitectureDecisionDto>>> generateDecisions(
            @PathVariable UUID projectId,
            @Valid @RequestBody DecisionRequest request) {
        List<ArchitectureDecisionDto> decisions = decisionService.generateDecisions(projectId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Architecture decisions generated successfully", decisions));
    }

    @GetMapping
    @Operation(summary = "Get current architecture decisions", description = "Retrieves all active (non-superseded) decisions for a project")
    public ResponseEntity<ApiResponse<List<ArchitectureDecisionDto>>> getDecisions(
            @PathVariable UUID projectId) {
        List<ArchitectureDecisionDto> decisions = decisionService.getDecisions(projectId);
        return ResponseEntity.ok(ApiResponse.success(decisions));
    }

    @GetMapping("/{decisionId}")
    @Operation(summary = "Get a specific decision", description = "Retrieves a single architecture decision by its database ID")
    public ResponseEntity<ApiResponse<ArchitectureDecisionDto>> getDecision(
            @PathVariable UUID projectId,
            @PathVariable UUID decisionId) {
        return decisionService.getDecisionById(decisionId)
                .map(d -> ResponseEntity.ok(ApiResponse.success(d)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/history")
    @Operation(summary = "Get decision history", description = "Retrieves the full version history of architecture decisions for a project")
    public ResponseEntity<ApiResponse<List<ArchitectureDecisionDto>>> getDecisionHistory(
            @PathVariable UUID projectId) {
        List<ArchitectureDecisionDto> history = decisionService.getDecisions(projectId);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/compare")
    @Operation(summary = "Compare decisions", description = "Compares the two most recent sets of decisions to show added, removed, and modified items")
    public ResponseEntity<ApiResponse<DecisionCompareResult>> compareDecisions(
            @PathVariable UUID projectId) {
        DecisionCompareResult result = decisionService.compareDecisions(projectId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/{decisionId}/explain")
    @Operation(summary = "Explain a decision", description = "Generates a detailed explanation for why a decision was made")
    public ResponseEntity<ApiResponse<DecisionExplanation>> explainDecision(
            @PathVariable UUID projectId,
            @PathVariable String decisionId) {
        DecisionExplanation explanation = decisionService.explainDecision(decisionId, projectId);
        return ResponseEntity.ok(ApiResponse.success(explanation));
    }
}
