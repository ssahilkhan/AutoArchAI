package com.autoarchai.controller;

import com.autoarchai.entity.Role;
import com.autoarchai.entity.User;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReasoningController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReasoningControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReasoningService reasoningService;

    private UUID projectId;
    private UUID documentId;
    private UUID sessionId;
    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        documentId = UUID.randomUUID();
        sessionId = UUID.randomUUID();
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("test@test.com")
                .role(Role.ROLE_USER)
                .build();
        userDetails = new CustomUserDetails(user);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities())
        );
    }

    @Test
    void shouldReasonDocument() throws Exception {
        ReasoningResultDto result = ReasoningResultDto.builder()
                .sessionId(sessionId)
                .documentId(documentId)
                .projectId(projectId)
                .aiProvider("mock")
                .promptVersion("2.0.0")
                .processingTimeMs(100)
                .tokenUsage(500)
                .validated(true)
                .requirementsAnalyzed(10)
                .observations(List.of())
                .build();

        when(reasoningService.reasonDocument(eq(documentId), eq(projectId), any(), eq("mock"), eq("requirement-analysis")))
                .thenReturn(result);

        ReasoningRequest request = new ReasoningRequest("mock", "requirement-analysis");

        mockMvc.perform(post("/api/projects/{projectId}/documents/{documentId}/reason", projectId, documentId)
                        .with(user(userDetails))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"provider\":\"mock\",\"promptTemplate\":\"requirement-analysis\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void shouldGetReasoningHistory() throws Exception {
        List<ReasoningSessionDto> history = List.of(
                ReasoningSessionDto.builder()
                        .id(sessionId).documentId(documentId).projectId(projectId)
                        .promptVersion("2.0.0").aiProvider("mock")
                        .processingTimeMs(100).tokenUsage(500)
                        .requirementsInputCount(10).validationStatus("PASSED")
                        .observationCount(3).build()
        );

        when(reasoningService.getReasoningHistory(documentId, projectId, userDetails.getId()))
                .thenReturn(history);

        mockMvc.perform(get("/api/projects/{projectId}/documents/{documentId}/reasoning", projectId, documentId)
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].aiProvider").value("mock"));
    }

    @Test
    void shouldGetReasoningResult() throws Exception {
        ReasoningResultDto result = ReasoningResultDto.builder()
                .sessionId(sessionId).documentId(documentId).projectId(projectId)
                .aiProvider("mock").promptVersion("2.0.0")
                .processingTimeMs(100).tokenUsage(500)
                .validated(true).requirementsAnalyzed(10)
                .observations(List.of()).build();

        when(reasoningService.getReasoningResult(documentId, sessionId, projectId, userDetails.getId()))
                .thenReturn(result);

        mockMvc.perform(get("/api/projects/{projectId}/documents/{documentId}/reasoning/{sessionId}",
                        projectId, documentId, sessionId)
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.aiProvider").value("mock"));
    }

    @Test
    void shouldGetIssues() throws Exception {
        List<RequirementIssueDto> issues = List.of(
                RequirementIssueDto.builder()
                        .id(UUID.randomUUID()).type("MISSING_REQUIREMENT")
                        .title("Missing error handling").description("No error handling specified")
                        .reason("No fault tolerance").evidence("No error states mentioned")
                        .supportingRequirementIds(List.of()).confidence(0.75)
                        .suggestion("Add error handling requirements").build()
        );

        when(reasoningService.getReasoningIssues(documentId, projectId, userDetails.getId()))
                .thenReturn(issues);

        mockMvc.perform(get("/api/projects/{projectId}/documents/{documentId}/issues", projectId, documentId)
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].type").value("MISSING_REQUIREMENT"));
    }

    @Test
    void shouldGetAmbiguities() throws Exception {
        List<RequirementAmbiguityDto> ambiguities = List.of(
                RequirementAmbiguityDto.builder()
                        .id(UUID.randomUUID()).title("Ambiguous term")
                        .description("Vague language used")
                        .reason("No measurable target")
                        .evidence("\"fast\" used")
                        .confidence(0.85)
                        .suggestion("Add measurable targets").build()
        );

        when(reasoningService.getReasoningAmbiguities(documentId, projectId, userDetails.getId()))
                .thenReturn(ambiguities);

        mockMvc.perform(get("/api/projects/{projectId}/documents/{documentId}/ambiguities", projectId, documentId)
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].confidence").value(0.85));
    }

    @Test
    void shouldGetDuplicates() throws Exception {
        List<RequirementDuplicateDto> duplicates = List.of(
                RequirementDuplicateDto.builder()
                        .id(UUID.randomUUID())
                        .requirementIds(List.of(UUID.randomUUID(), UUID.randomUUID()))
                        .title("Duplicate auth requirements")
                        .description("Same functionality").reason("Overlapping")
                        .evidence("Both describe login").confidence(0.95)
                        .suggestion("Merge").build()
        );

        when(reasoningService.getReasoningDuplicates(documentId, projectId, userDetails.getId()))
                .thenReturn(duplicates);

        mockMvc.perform(get("/api/projects/{projectId}/documents/{documentId}/duplicates", projectId, documentId)
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].confidence").value(0.95));
    }

    @Test
    void shouldGetConflicts() throws Exception {
        List<RequirementConflictDto> conflicts = List.of(
                RequirementConflictDto.builder()
                        .id(UUID.randomUUID())
                        .requirementIds(List.of(UUID.randomUUID(), UUID.randomUUID()))
                        .title("Conflicting requirements")
                        .description("Two requirements contradict")
                        .reason("Different approaches")
                        .evidence("FR-001 says X, FR-002 says not X")
                        .confidence(0.9)
                        .suggestion("Resolve").build()
        );

        when(reasoningService.getReasoningConflicts(documentId, projectId, userDetails.getId()))
                .thenReturn(conflicts);

        mockMvc.perform(get("/api/projects/{projectId}/documents/{documentId}/conflicts", projectId, documentId)
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].confidence").value(0.9));
    }

    @Test
    void shouldGetSummary() throws Exception {
        RequirementSummaryDto summary = RequirementSummaryDto.builder()
                .totalRequirements(10).functionalCount(5).nonFunctionalCount(3)
                .businessRuleCount(1).constraintCount(1).externalInterfaceCount(0)
                .totalIssues(3).issuesByType(Map.of("AMBIGUOUS", 2, "MISSING", 1))
                .averageConfidence(0.85)
                .latestSessionId(sessionId.toString())
                .validated(true)
                .build();

        when(reasoningService.getReasoningSummary(documentId, projectId, userDetails.getId()))
                .thenReturn(summary);

        mockMvc.perform(get("/api/projects/{projectId}/documents/{documentId}/summary", projectId, documentId)
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalRequirements").value(10))
                .andExpect(jsonPath("$.data.validated").value(true));
    }

}
