package com.autoarchai.model.controller;

import com.autoarchai.common.ApiResponse;
import com.autoarchai.model.dto.*;
import com.autoarchai.model.entity.ModelFormat;
import com.autoarchai.model.service.ArchitectureService;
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
@Tag(name = "Architecture Model", description = "Intelligent Architecture Modeling Engine (IAME)")
public class ArchitectureController {

    private final ArchitectureService architectureService;

    @PostMapping("/api/projects/{projectId}/architecture-model")
    @Operation(summary = "Build architecture model", description = "Generates an architecture model from current architecture decisions")
    public ResponseEntity<ApiResponse<ArchitectureModelDto>> buildModel(
            @PathVariable UUID projectId) {
        ArchitectureModelDto model = architectureService.buildModel(projectId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Architecture model built successfully", model));
    }

    @GetMapping("/api/projects/{projectId}/architecture-model")
    @Operation(summary = "Get latest architecture model", description = "Retrieves the latest architecture model for a project")
    public ResponseEntity<ApiResponse<ArchitectureModelDto>> getModel(
            @PathVariable UUID projectId) {
        ArchitectureModelDto model = architectureService.getModel(projectId);
        return ResponseEntity.ok(ApiResponse.success(model));
    }

    @GetMapping("/api/architecture/{modelId}")
    @Operation(summary = "Get architecture model by ID", description = "Retrieves a specific architecture model by its ID")
    public ResponseEntity<ApiResponse<ArchitectureModelDto>> getModelById(
            @PathVariable UUID modelId) {
        ArchitectureModelDto model = architectureService.getModelById(modelId);
        return ResponseEntity.ok(ApiResponse.success(model));
    }

    @GetMapping("/api/architecture/{modelId}/graph")
    @Operation(summary = "Get architecture graph", description = "Returns the full graph representation with nodes, edges, and statistics")
    public ResponseEntity<ApiResponse<ArchitectureGraphDto>> getGraph(
            @PathVariable UUID modelId) {
        ArchitectureGraphDto graph = architectureService.getGraph(modelId);
        return ResponseEntity.ok(ApiResponse.success(graph));
    }

    @GetMapping("/api/architecture/{modelId}/nodes")
    @Operation(summary = "Get all architecture nodes", description = "Returns all architecture elements as graph nodes")
    public ResponseEntity<ApiResponse<List<ArchitectureElementDto>>> getNodes(
            @PathVariable UUID modelId) {
        List<ArchitectureElementDto> nodes = architectureService.getNodes(modelId);
        return ResponseEntity.ok(ApiResponse.success(nodes));
    }

    @GetMapping("/api/architecture/{modelId}/edges")
    @Operation(summary = "Get all architecture edges", description = "Returns all architecture relationships as graph edges")
    public ResponseEntity<ApiResponse<List<ArchitectureRelationshipDto>>> getEdges(
            @PathVariable UUID modelId) {
        List<ArchitectureRelationshipDto> edges = architectureService.getEdges(modelId);
        return ResponseEntity.ok(ApiResponse.success(edges));
    }

    @GetMapping("/api/architecture/{modelId}/validation")
    @Operation(summary = "Validate architecture model", description = "Runs consistency checks and returns validation results")
    public ResponseEntity<ApiResponse<ValidationResult>> validate(
            @PathVariable UUID modelId) {
        ValidationResult result = architectureService.validate(modelId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/api/projects/{projectId}/architecture-model/history")
    @Operation(summary = "Get architecture model history", description = "Returns all versions of the architecture model for a project")
    public ResponseEntity<ApiResponse<List<ArchitectureModelDto>>> getHistory(
            @PathVariable UUID projectId) {
        List<ArchitectureModelDto> history = architectureService.getHistory(projectId);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @PostMapping("/api/architecture/import")
    @Operation(summary = "Import architecture model", description = "Imports an architecture model from JSON or YAML content")
    public ResponseEntity<ApiResponse<SerializedModel>> importModel(
            @RequestParam UUID projectId,
            @RequestParam(defaultValue = "JSON") ModelFormat format,
            @RequestBody String content) {
        SerializedModel model = architectureService.importModel(projectId, content, format);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Architecture model imported successfully", model));
    }

    @GetMapping("/api/architecture/{modelId}/export")
    @Operation(summary = "Export architecture model", description = "Exports the architecture model in JSON or YAML format")
    public ResponseEntity<ApiResponse<String>> exportModel(
            @PathVariable UUID modelId,
            @RequestParam(defaultValue = "JSON") ModelFormat format) {
        String content = architectureService.exportModel(modelId, format);
        return ResponseEntity.ok(ApiResponse.success(content));
    }
}
