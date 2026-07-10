package com.autoarchai.controller;

import com.autoarchai.common.ApiResponse;
import com.autoarchai.dto.DocumentResponse;
import com.autoarchai.dto.DocumentResponse.DocumentVersionDto;
import com.autoarchai.dto.DocumentUploadResponse;
import com.autoarchai.security.CustomUserDetails;
import com.autoarchai.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/documents")
@RequiredArgsConstructor
@Tag(name = "Documents", description = "Document ingestion and management endpoints")
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a document to a project",
            description = "Uploads a PDF, DOCX, or TXT file. Creates a new document version. " +
                    "Validates file type, size, and checksum for duplicates.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Document uploaded successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid file type or validation error"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Duplicate document detected")
    })
    public ResponseEntity<ApiResponse<DocumentUploadResponse>> uploadDocument(
            @PathVariable UUID projectId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        DocumentUploadResponse response = documentService.uploadDocument(projectId, file, userDetails.getId());
        return ResponseEntity.status(201).body(ApiResponse.success("Document uploaded successfully", response));
    }

    @GetMapping
    @Operation(summary = "List all documents in a project")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> getProjectDocuments(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<DocumentResponse> documents = documentService.getProjectDocuments(projectId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(documents));
    }

    @GetMapping("/{documentId}")
    @Operation(summary = "Get document details by ID")
    public ResponseEntity<ApiResponse<DocumentResponse>> getDocument(
            @PathVariable UUID projectId,
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        DocumentResponse document = documentService.getDocument(documentId, projectId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(document));
    }

    @GetMapping("/{documentId}/versions")
    @Operation(summary = "Get version history for a document")
    public ResponseEntity<ApiResponse<List<DocumentVersionDto>>> getDocumentVersions(
            @PathVariable UUID projectId,
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<DocumentVersionDto> versions = documentService.getDocumentVersions(documentId, projectId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(versions));
    }

    @GetMapping("/{documentId}/download")
    @Operation(summary = "Download the latest version of a document")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable UUID projectId,
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        DocumentResponse doc = documentService.getDocument(documentId, projectId, userDetails.getId());
        Resource resource = documentService.downloadDocument(documentId, projectId, userDetails.getId());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + doc.getOriginalFilename() + "\"")
                .body(resource);
    }

    @GetMapping("/{documentId}/versions/{versionNumber}/download")
    @Operation(summary = "Download a specific version of a document")
    public ResponseEntity<Resource> downloadDocumentVersion(
            @PathVariable UUID projectId,
            @PathVariable UUID documentId,
            @PathVariable Integer versionNumber,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        DocumentResponse doc = documentService.getDocument(documentId, projectId, userDetails.getId());
        Resource resource = documentService.downloadDocumentVersion(documentId, projectId, versionNumber, userDetails.getId());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + doc.getOriginalFilename() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{documentId}")
    @Operation(summary = "Delete a document and all its versions")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(
            @PathVariable UUID projectId,
            @PathVariable UUID documentId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        documentService.deleteDocument(documentId, projectId, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success("Document deleted successfully", null));
    }

}
