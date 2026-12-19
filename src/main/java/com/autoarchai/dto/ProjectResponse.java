package com.autoarchai.dto;

import com.autoarchai.entity.ProjectStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Project response")
public class ProjectResponse {

    @Schema(description = "Project UUID", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "Owner's UUID", example = "550e8400-e29b-41d4-a716-446655440001")
    private UUID ownerId;

    @Schema(description = "Project name", example = "E-Commerce Platform")
    private String projectName;

    @Schema(description = "Project description")
    private String projectDescription;

    @Schema(description = "Project status", example = "DRAFT")
    private ProjectStatus projectStatus;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;

}
