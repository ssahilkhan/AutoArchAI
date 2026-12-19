package com.autoarchai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Project creation/update request")
public class ProjectRequest {

    @NotBlank(message = "Project name is required")
    @Size(min = 3, max = 255, message = "Project name must be between 3 and 255 characters")
    @Schema(description = "Project name", example = "E-Commerce Platform")
    private String projectName;

    @Size(max = 5000, message = "Project description must not exceed 5000 characters")
    @Schema(description = "Project description", example = "A microservices-based e-commerce platform")
    private String projectDescription;

}
