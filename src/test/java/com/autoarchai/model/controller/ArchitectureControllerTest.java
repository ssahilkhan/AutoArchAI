package com.autoarchai.model.controller;

import com.autoarchai.common.ApiResponse;
import com.autoarchai.model.dto.ArchitectureModelDto;
import com.autoarchai.model.service.ArchitectureService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ArchitectureControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ArchitectureService architectureService;

    private ArchitectureModelDto createTestModel(UUID projectId) {
        return ArchitectureModelDto.builder()
                .id(UUID.randomUUID())
                .projectId(projectId)
                .modelName("Test Model")
                .description("Test")
                .version(1)
                .decisionVersion(1)
                .elementCount(5)
                .relationshipCount(3)
                .isValid(true)
                .validationErrorCount(0)
                .elements(List.of())
                .relationships(List.of())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @WithMockUser
    void buildModelReturns201() throws Exception {
        UUID projectId = UUID.randomUUID();
        when(architectureService.buildModel(any())).thenReturn(createTestModel(projectId));
        mockMvc.perform(post("/api/projects/" + projectId + "/architecture-model"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.modelName").value("Test Model"));
    }

    @Test
    @WithMockUser
    void getModelReturns200() throws Exception {
        UUID projectId = UUID.randomUUID();
        when(architectureService.getModel(any())).thenReturn(createTestModel(projectId));
        mockMvc.perform(get("/api/projects/" + projectId + "/architecture-model"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser
    void getModelByIdReturns200() throws Exception {
        UUID modelId = UUID.randomUUID();
        when(architectureService.getModelById(any())).thenReturn(createTestModel(UUID.randomUUID()));
        mockMvc.perform(get("/api/architecture/" + modelId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser
    void getGraphReturns200() throws Exception {
        UUID modelId = UUID.randomUUID();
        com.autoarchai.model.dto.ArchitectureGraphDto graph = com.autoarchai.model.dto.ArchitectureGraphDto.builder()
                .modelId(modelId)
                .nodes(List.of())
                .edges(List.of())
                .nodeCount(0)
                .edgeCount(0)
                .nodesByType(java.util.Map.of())
                .edgesByType(java.util.Map.of())
                .build();
        when(architectureService.getGraph(any())).thenReturn(graph);
        mockMvc.perform(get("/api/architecture/" + modelId + "/graph"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser
    void getNodesReturns200() throws Exception {
        UUID modelId = UUID.randomUUID();
        when(architectureService.getNodes(any())).thenReturn(List.of());
        mockMvc.perform(get("/api/architecture/" + modelId + "/nodes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser
    void getEdgesReturns200() throws Exception {
        UUID modelId = UUID.randomUUID();
        when(architectureService.getEdges(any())).thenReturn(List.of());
        mockMvc.perform(get("/api/architecture/" + modelId + "/edges"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser
    void validateReturns200() throws Exception {
        UUID modelId = UUID.randomUUID();
        com.autoarchai.model.dto.ValidationResult validation = com.autoarchai.model.dto.ValidationResult.builder()
                .valid(true)
                .errorCount(0)
                .warningCount(0)
                .infoCount(0)
                .issues(List.of())
                .build();
        when(architectureService.validate(any())).thenReturn(validation);
        mockMvc.perform(get("/api/architecture/" + modelId + "/validation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.valid").value(true));
    }

    @Test
    @WithMockUser
    void getHistoryReturns200() throws Exception {
        UUID projectId = UUID.randomUUID();
        when(architectureService.getHistory(any())).thenReturn(List.of(createTestModel(projectId)));
        mockMvc.perform(get("/api/projects/" + projectId + "/architecture-model/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser
    void exportModelReturns200() throws Exception {
        UUID modelId = UUID.randomUUID();
        when(architectureService.exportModel(any(), any())).thenReturn("{\"formatVersion\":\"1.0.0\"}");
        mockMvc.perform(get("/api/architecture/" + modelId + "/export")
                        .param("format", "JSON"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
