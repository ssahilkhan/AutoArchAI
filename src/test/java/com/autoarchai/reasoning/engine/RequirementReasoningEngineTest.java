package com.autoarchai.reasoning.engine;

import com.autoarchai.dto.ParseResultDto;
import com.autoarchai.dto.RequirementDto;
import com.autoarchai.dto.RequirementRelationshipDto;
import com.autoarchai.reasoning.context.ContextBuilder;
import com.autoarchai.reasoning.entity.ReasoningObservation;
import com.autoarchai.reasoning.provider.AIProviderFactory;
import com.autoarchai.reasoning.provider.MockAIProvider;
import com.autoarchai.reasoning.prompt.PromptEngine;
import com.autoarchai.reasoning.validation.EngineeringValidator;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RequirementReasoningEngineTest {

    private RequirementReasoningEngine engine;
    private UUID documentId;
    private UUID projectId;
    private ParseResultDto parseResult;

    @BeforeEach
    void setUp() {
        MockAIProvider mockProvider = new MockAIProvider();
        mockProvider.init();
        AIProviderFactory factory = new AIProviderFactory(List.of(mockProvider));
        ContextBuilder contextBuilder = new ContextBuilder();
        PromptEngine promptEngine = new PromptEngine();
        EngineeringValidator validator = new EngineeringValidator();
        ObjectMapper objectMapper = new ObjectMapper();

        engine = new RequirementReasoningEngine(
                promptEngine, contextBuilder, factory, validator, objectMapper);

        documentId = UUID.randomUUID();
        projectId = UUID.randomUUID();

        var req = RequirementDto.builder()
                .id(UUID.randomUUID())
                .documentId(documentId)
                .requirementType("FUNCTIONAL")
                .requirementIdentifier("FR-001")
                .title("Test")
                .description("The system shall allow users to log in")
                .confidenceScore(0.95)
                .build();

        parseResult = ParseResultDto.builder()
                .sectionCount(0)
                .requirementCount(1)
                .relationshipCount(0)
                .keywordCount(0)
                .sections(List.of())
                .requirements(List.of(req))
                .relationships(List.of())
                .build();
    }

    @Test
    void shouldReturnReasoningResult() {
        ReasoningResult result = engine.reason(documentId, projectId, parseResult, "mock", "requirement-analysis");
        assertNotNull(result);
        assertNotNull(result.session());
        assertFalse(result.observations().isEmpty());
        assertTrue(result.processingTimeMs() >= 0);
        assertEquals("mock", result.aiProvider());
    }

    @Test
    void shouldReturnObservations() {
        ReasoningResult result = engine.reason(documentId, projectId, parseResult, "mock", "requirement-analysis");
        assertFalse(result.observations().isEmpty());
        var obs = result.observations().getFirst();
        assertNotNull(obs.getObservationType());
        assertNotNull(obs.getTitle());
        assertFalse(obs.getDescription().isEmpty());
    }

    @Test
    void shouldAnalyzeCrossReferences() {
        List<ReasoningObservation> observations = engine.analyzeRequirementSet(
                parseResult.requirements(), parseResult.relationships(),
                documentId, projectId, "mock");

        assertNotNull(observations);
        assertFalse(observations.isEmpty());
    }

    @Test
    void shouldNotUseNonexistentProvider() {
        assertThrows(IllegalArgumentException.class, () ->
                engine.reason(documentId, projectId, parseResult, "ghost", "requirement-analysis"));
    }

}
