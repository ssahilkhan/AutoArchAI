package com.autoarchai.controller;

import com.autoarchai.common.ApiResponse;
import com.autoarchai.reasoning.dto.ReasoningRequest;
import com.autoarchai.reasoning.dto.ReasoningResultDto;
import com.autoarchai.reasoning.dto.ReasoningSessionDto;
import com.autoarchai.reasoning.dto.RequirementAmbiguityDto;
import com.autoarchai.reasoning.dto.RequirementConflictDto;
import com.autoarchai.reasoning.dto.RequirementDuplicateDto;
import com.autoarchai.reasoning.dto.RequirementIssueDto;
import com.autoarchai.reasoning.dto.RequirementSummaryDto;
import com.autoarchai.security.CustomUserDetails;
import com.autoarchai.service.ReasoningService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/documents/{documentId}")
@RequiredArgsConstructor
@Tag(name = "Requirement Reasoning", description = "AI-powered requirement analysis and reasoning via the Hybrid Requirement Reasoning Engine (HRRE)")
public class ReasoningController {

    private final ReasoningService reasoningService;

    @PostMapping("/reason")
    @Operation(summary = "Run requirement reasoning on a parsed document",
            description = "Uses AI to analyze parsed requirements and identify issues. " +
                    "Requires the document to be parsed first. " +
                    "The AI provider and prompt template can be specified in the request body.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Reasoning completed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Document not parsed yet"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
                    description = "Access denied")
    })
    public ResponseEntity<ApiResponse<ReasoningResultDto>> reasonDocument(
            @PathVariable UUID projectId,
            @PathVariable UUID documentId,
            @Valid @RequestBody ReasoningRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        ReasoningResultDto result = reasoningService.reasonDocument(
                documentId, projectId, userDetails.getId(),
                request.provider(), request.promptTemplate());
        return ResponseEntity.ok(ApiResponse.success("Reasoning completed", result));
    }

    @GetMapping("/reasoning")
    @Operation(summary = "Get reasoning history for a document",
            description = "Returns all reasoning sessions for the document, ordered by most recent first.")
    public ResponseEntity<ApiResponse<List<ReasoningSessionDto>>> getReasoningHistory(
            @PathVariable UUID projectId,
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<ReasoningSessionDto> history = reasoningService.getReasoningHistory(
                documentId, projectId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/reasoning/{sessionId}")
    @Operation(summary = "Get detailed reasoning result for a specific session",
            description = "Returns the complete reasoning result including all observations for a specific session.")
    public ResponseEntity<ApiResponse<ReasoningResultDto>> getReasoningResult(
            @PathVariable UUID projectId,
            @PathVariable UUID documentId,
            @PathVariable UUID sessionId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        ReasoningResultDto result = reasoningService.getReasoningResult(
                documentId, sessionId, projectId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/issues")
    @Operation(summary = "Get requirement issues from the latest reasoning session",
            description = "Returns missing, incomplete, and inconsistent requirements identified during reasoning.")
    public ResponseEntity<ApiResponse<List<RequirementIssueDto>>> getIssues(
            @PathVariable UUID projectId,
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<RequirementIssueDto> issues = reasoningService.getReasoningIssues(
                documentId, projectId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(issues));
    }

    @GetMapping("/ambiguities")
    @Operation(summary = "Get ambiguous requirements from the latest reasoning session",
            description = "Returns requirements identified as ambiguous with vague or subjective terms.")
    public ResponseEntity<ApiResponse<List<RequirementAmbiguityDto>>> getAmbiguities(
            @PathVariable UUID projectId,
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<RequirementAmbiguityDto> ambiguities = reasoningService.getReasoningAmbiguities(
                documentId, projectId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(ambiguities));
    }

    @GetMapping("/duplicates")
    @Operation(summary = "Get duplicate requirements from the latest reasoning session",
            description = "Returns requirements identified as duplicates with similar or overlapping scope.")
    public ResponseEntity<ApiResponse<List<RequirementDuplicateDto>>> getDuplicates(
            @PathVariable UUID projectId,
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<RequirementDuplicateDto> duplicates = reasoningService.getReasoningDuplicates(
                documentId, projectId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(duplicates));
    }

    @GetMapping("/conflicts")
    @Operation(summary = "Get conflicting requirements from the latest reasoning session",
            description = "Returns requirements that contradict each other.")
    public ResponseEntity<ApiResponse<List<RequirementConflictDto>>> getConflicts(
            @PathVariable UUID projectId,
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<RequirementConflictDto> conflicts = reasoningService.getReasoningConflicts(
                documentId, projectId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(conflicts));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get requirement and reasoning summary",
            description = "Returns a summary of requirements and the latest reasoning results for the document.")
    public ResponseEntity<ApiResponse<RequirementSummaryDto>> getSummary(
            @PathVariable UUID projectId,
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        RequirementSummaryDto summary = reasoningService.getReasoningSummary(
                documentId, projectId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

}
