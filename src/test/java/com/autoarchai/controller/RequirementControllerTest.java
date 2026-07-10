package com.autoarchai.controller;

import com.autoarchai.dto.ParseResultDto;
import com.autoarchai.dto.RequirementDto;
import com.autoarchai.dto.RequirementRelationshipDto;
import com.autoarchai.dto.RequirementSectionDto;
import com.autoarchai.entity.User;
import com.autoarchai.security.CustomUserDetails;
import com.autoarchai.service.RequirementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RequirementController.class)
@AutoConfigureMockMvc(addFilters = false)
class RequirementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RequirementService requirementService;

    private UUID projectId;
    private UUID documentId;
    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        User user = User.builder()
                .id(userId)
                .email("test@test.com")
                .role(com.autoarchai.entity.Role.ROLE_USER)
                .build();
        userDetails = new CustomUserDetails(user);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities())
        );
    }

    @Test
    void getProjectRequirements_returnsOk() throws Exception {
        when(requirementService.getProjectRequirements(any(), any()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/projects/{projectId}/requirements", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void getRequirement_returnsOk() throws Exception {
        UUID reqId = UUID.randomUUID();
        when(requirementService.getRequirement(any(), any()))
                .thenReturn(RequirementDto.builder()
                        .id(reqId)
                        .requirementIdentifier("FR-001")
                        .build());

        mockMvc.perform(get("/api/requirements/{id}", reqId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.requirementIdentifier").value("FR-001"));
    }

    @Test
    void getDocumentSections_returnsOk() throws Exception {
        when(requirementService.getDocumentSections(any(), any()))
                .thenReturn(List.of(RequirementSectionDto.builder()
                        .sectionNumber("1")
                        .sectionTitle("Introduction")
                        .build()));

        mockMvc.perform(get("/api/documents/{documentId}/sections", documentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].sectionNumber").value("1"));
    }

    @Test
    void getDocumentRelationships_returnsOk() throws Exception {
        when(requirementService.getDocumentRelationships(any(), any()))
                .thenReturn(List.of(RequirementRelationshipDto.builder()
                        .relationshipType("USES")
                        .build()));

        mockMvc.perform(get("/api/documents/{documentId}/relationships", documentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].relationshipType").value("USES"));
    }

    @Test
    void getDocumentKeywords_returnsOk() throws Exception {
        when(requirementService.getDocumentKeywords(any(), any()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/documents/{documentId}/keywords", documentId))
                .andExpect(status().isOk());
    }

    @Test
    void parseDocument_returnsOk() throws Exception {
        when(requirementService.parseDocument(any(), any()))
                .thenReturn(ParseResultDto.builder()
                        .sectionCount(5)
                        .requirementCount(10)
                        .build());

        mockMvc.perform(post("/api/documents/{documentId}/parse", documentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sectionCount").value(5))
                .andExpect(jsonPath("$.data.requirementCount").value(10));
    }

    @Test
    void deleteDocumentRequirements_returnsOk() throws Exception {
        mockMvc.perform(delete("/api/documents/{documentId}/requirements", documentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
