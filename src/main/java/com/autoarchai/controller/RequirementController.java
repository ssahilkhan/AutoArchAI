package com.autoarchai.controller;

import com.autoarchai.common.ApiResponse;
import com.autoarchai.dto.ParseResultDto;
import com.autoarchai.dto.RequirementDto;
import com.autoarchai.dto.RequirementKeywordDto;
import com.autoarchai.dto.RequirementRelationshipDto;
import com.autoarchai.dto.RequirementSectionDto;
import com.autoarchai.security.CustomUserDetails;
import com.autoarchai.service.RequirementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Requirements", description = "Requirement Intelligence Module - parse, extract, and manage requirements from documents")
public class RequirementController {

    private final RequirementService requirementService;

    @GetMapping("/projects/{projectId}/requirements")
    @Operation(summary = "Get all requirements for a project",
            description = "Retrieves all extracted requirements across all documents in a project")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Requirements retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Project not found")
    })
    public ResponseEntity<ApiResponse<List<RequirementDto>>> getProjectRequirements(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<RequirementDto> requirements = requirementService.getProjectRequirements(projectId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(requirements));
    }

    @GetMapping("/requirements/{id}")
    @Operation(summary = "Get a single requirement by ID",
            description = "Retrieves a specific requirement with its details and keywords")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Requirement found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Requirement not found")
    })
    public ResponseEntity<ApiResponse<RequirementDto>> getRequirement(
            @PathVariable UUID id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        RequirementDto requirement = requirementService.getRequirement(id, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(requirement));
    }

    @GetMapping("/documents/{documentId}/sections")
    @Operation(summary = "Get detected sections for a document",
            description = "Returns the hierarchical section structure detected during parsing")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Sections retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Document not found")
    })
    public ResponseEntity<ApiResponse<List<RequirementSectionDto>>> getDocumentSections(
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<RequirementSectionDto> sections = requirementService.getDocumentSections(documentId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(sections));
    }

    @GetMapping("/documents/{documentId}/relationships")
    @Operation(summary = "Get requirement relationships for a document",
            description = "Returns the relationships detected between requirements in a document")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Relationships retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Document not found")
    })
    public ResponseEntity<ApiResponse<List<RequirementRelationshipDto>>> getDocumentRelationships(
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<RequirementRelationshipDto> relationships = requirementService.getDocumentRelationships(documentId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(relationships));
    }

    @GetMapping("/documents/{documentId}/keywords")
    @Operation(summary = "Get extracted keywords for a document",
            description = "Returns all keywords extracted from requirements in a document, sorted by weight")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Keywords retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Document not found")
    })
    public ResponseEntity<ApiResponse<List<RequirementKeywordDto>>> getDocumentKeywords(
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<RequirementKeywordDto> keywords = requirementService.getDocumentKeywords(documentId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(keywords));
    }

    @PostMapping("/documents/{documentId}/parse")
    @Operation(summary = "Parse a document for requirements",
            description = "Triggers requirement extraction on a previously uploaded document. " +
                    "Detects sections, extracts requirements, classifies them, builds relationships, " +
                    "extracts keywords, and computes confidence scores. Parsing is repeatable and produces stable IDs.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Document parsed successfully",
                    content = @Content(schema = @Schema(implementation = ParseResultDto.class),
                            examples = @ExampleObject(value = "{\"sectionCount\":5,\"requirementCount\":12,\"relationshipCount\":3,\"keywordCount\":48,\"processingTimeMs\":234,\"sections\":[],\"requirements\":[],\"relationships\":[]}"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Document not found")
    })
    public ResponseEntity<ApiResponse<ParseResultDto>> parseDocument(
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        ParseResultDto result = requirementService.parseDocument(documentId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success("Document parsed successfully", result));
    }

    @DeleteMapping("/documents/{documentId}/requirements")
    @Operation(summary = "Delete all parsed requirements for a document",
            description = "Removes all extracted requirements, sections, relationships, and keywords for a document")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Requirements deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Document not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteDocumentRequirements(
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        requirementService.deleteDocumentRequirements(documentId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success("Requirements deleted successfully", null));
    }
}
