package com.autoarchai.reasoning.dto;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ReasoningDtoTest {

    @Test
    void shouldCreateReasoningRequest() {
        ReasoningRequest req = new ReasoningRequest("mock", "requirement-analysis");
        assertEquals("mock", req.provider());
        assertEquals("requirement-analysis", req.promptTemplate());
    }

    @Test
    void shouldCreateReasoningRequestWithDefaults() {
        ReasoningRequest req = new ReasoningRequest();
        assertNull(req.provider());
        assertNull(req.promptTemplate());
    }

    @Test
    void shouldCreateReasoningResultDto() {
        ReasoningResultDto dto = ReasoningResultDto.builder()
                .sessionId(UUID.randomUUID())
                .documentId(UUID.randomUUID())
                .projectId(UUID.randomUUID())
                .aiProvider("mock")
                .promptVersion("2.0.0")
                .processingTimeMs(100)
                .tokenUsage(500)
                .validated(true)
                .requirementsAnalyzed(10)
                .observations(List.of())
                .build();

        assertNotNull(dto);
        assertTrue(dto.validated());
        assertEquals("mock", dto.aiProvider());
    }

    @Test
    void shouldCreateRequirementIssueDto() {
        RequirementIssueDto dto = RequirementIssueDto.builder()
                .id(UUID.randomUUID())
                .type("AMBIGUOUS_REQUIREMENT")
                .title("Ambiguous term")
                .description("Description")
                .reason("Reason")
                .evidence("Evidence")
                .supportingRequirementIds(List.of())
                .confidence(0.85)
                .suggestion("Fix it")
                .build();

        assertEquals("AMBIGUOUS_REQUIREMENT", dto.type());
        assertEquals(0.85, dto.confidence());
    }

    @Test
    void shouldCreateRequirementAmbiguityDto() {
        RequirementAmbiguityDto dto = RequirementAmbiguityDto.builder()
                .id(UUID.randomUUID())
                .requirementId(UUID.randomUUID())
                .requirementIdentifier("FR-001")
                .title("Ambiguous performance target")
                .description("Uses vague terms")
                .reason("No measurable target")
                .evidence("\"fast\" used without definition")
                .confidence(0.85)
                .suggestion("Add measurable targets")
                .build();

        assertEquals("FR-001", dto.requirementIdentifier());
        assertEquals(0.85, dto.confidence());
    }

    @Test
    void shouldCreateRequirementConflictDto() {
        RequirementConflictDto dto = RequirementConflictDto.builder()
                .id(UUID.randomUUID())
                .requirementIds(List.of(UUID.randomUUID(), UUID.randomUUID()))
                .requirementIdentifiers(List.of("FR-001", "FR-002"))
                .title("Conflicting requirements")
                .description("Two requirements contradict")
                .reason("Different approaches")
                .evidence("FR-001 says X, FR-002 says not X")
                .confidence(0.9)
                .suggestion("Resolve contradiction")
                .build();

        assertEquals(2, dto.requirementIds().size());
        assertEquals("FR-001", dto.requirementIdentifiers().getFirst());
    }

    @Test
    void shouldCreateRequirementDuplicateDto() {
        RequirementDuplicateDto dto = RequirementDuplicateDto.builder()
                .id(UUID.randomUUID())
                .requirementIds(List.of(UUID.randomUUID(), UUID.randomUUID()))
                .requirementIdentifiers(List.of("FR-001", "FR-002"))
                .title("Duplicate requirements")
                .description("Same functionality described twice")
                .reason("Overlapping scope")
                .evidence("Both describe login flow")
                .confidence(0.95)
                .suggestion("Merge into one")
                .build();

        assertEquals(2, dto.requirementIds().size());
        assertEquals(0.95, dto.confidence());
    }

    @Test
    void shouldCreateRequirementSummaryDto() {
        RequirementSummaryDto dto = RequirementSummaryDto.builder()
                .totalRequirements(10)
                .functionalCount(5)
                .nonFunctionalCount(3)
                .businessRuleCount(1)
                .constraintCount(1)
                .externalInterfaceCount(0)
                .totalIssues(3)
                .issuesByType(Map.of("AMBIGUOUS", 2, "MISSING", 1))
                .averageConfidence(0.85)
                .latestSessionId(UUID.randomUUID().toString())
                .validated(true)
                .build();

        assertEquals(10, dto.totalRequirements());
        assertTrue(dto.validated());
        assertEquals(2, dto.issuesByType().get("AMBIGUOUS"));
    }

    @Test
    void shouldCreateReasoningSessionDto() {
        ReasoningSessionDto dto = ReasoningSessionDto.builder()
                .id(UUID.randomUUID())
                .documentId(UUID.randomUUID())
                .projectId(UUID.randomUUID())
                .promptVersion("2.0.0")
                .aiProvider("mock")
                .processingTimeMs(150)
                .tokenUsage(500)
                .requirementsInputCount(10)
                .validationStatus("PASSED")
                .observationCount(5)
                .build();

        assertNotNull(dto);
        assertEquals("mock", dto.aiProvider());
        assertEquals(5, dto.observationCount());
    }

}
