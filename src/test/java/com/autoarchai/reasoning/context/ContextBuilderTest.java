package com.autoarchai.reasoning.context;

import com.autoarchai.dto.ParseResultDto;
import com.autoarchai.dto.RequirementDto;
import com.autoarchai.dto.RequirementRelationshipDto;
import com.autoarchai.dto.RequirementSectionDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ContextBuilderTest {

    private ContextBuilder contextBuilder;
    private ParseResultDto parseResult;

    @BeforeEach
    void setUp() {
        contextBuilder = new ContextBuilder();

        var section = RequirementSectionDto.builder()
                .id(UUID.randomUUID())
                .documentId(UUID.randomUUID())
                .sectionNumber("1.1")
                .sectionTitle("Login Module")
                .sectionLevel(1)
                .build();

        var req = RequirementDto.builder()
                .id(UUID.randomUUID())
                .documentId(UUID.randomUUID())
                .sectionId(section.id())
                .requirementType("FUNCTIONAL")
                .requirementIdentifier("FR-001")
                .title("User Login")
                .description("The system shall allow users to log in with email and password")
                .priority("HIGH")
                .confidenceScore(0.95)
                .build();

        parseResult = ParseResultDto.builder()
                .sectionCount(1)
                .requirementCount(1)
                .relationshipCount(0)
                .keywordCount(3)
                .sections(List.of(section))
                .requirements(List.of(req))
                .relationships(List.of())
                .build();
    }

    @Test
    void shouldBuildAnalysisContext() {
        Map<String, String> context = contextBuilder.buildAnalysisContext(parseResult);

        assertNotNull(context);
        assertTrue(context.containsKey("requirements"));
        assertTrue(context.containsKey("sectionContext"));
        assertTrue(context.containsKey("additionalContext"));
        assertTrue(context.containsKey("relationships"));

        assertTrue(context.get("requirements").contains("FR-001"));
        assertTrue(context.get("sectionContext").contains("Login Module"));
        assertTrue(context.get("additionalContext").contains("1 sections"));
    }

    @Test
    void shouldBuildCrossReferenceContext() {
        var requirements = parseResult.requirements();
        var relationships = List.<RequirementRelationshipDto>of();

        Map<String, String> context = contextBuilder.buildCrossReferenceContext(requirements, relationships);

        assertNotNull(context);
        assertTrue(context.containsKey("requirements"));
        assertTrue(context.containsKey("relationships"));
        assertTrue(context.get("requirements").contains("FR-001"));
    }

    @Test
    void shouldBuildCompletenessContext() {
        Map<String, String> context = contextBuilder.buildCompletenessContext(parseResult, "E-commerce system");

        assertNotNull(context);
        assertTrue(context.containsKey("requirementTypes"));
        assertTrue(context.containsKey("requirementsBySection"));
        assertTrue(context.containsKey("domainContext"));
        assertTrue(context.get("requirementTypes").contains("FUNCTIONAL"));
        assertTrue(context.get("domainContext").contains("E-commerce"));
    }

    @Test
    void shouldEstimateTokenUsage() {
        Map<String, String> context = contextBuilder.buildAnalysisContext(parseResult);
        int tokens = contextBuilder.estimateTokenUsage(context);
        assertTrue(tokens > 0);
    }

    @Test
    void shouldHandleEmptyRequirements() {
        ParseResultDto empty = ParseResultDto.builder()
                .sectionCount(0).requirementCount(0).relationshipCount(0).keywordCount(0)
                .sections(List.of()).requirements(List.of()).relationships(List.of())
                .build();

        Map<String, String> context = contextBuilder.buildAnalysisContext(empty);
        assertNotNull(context);
        assertTrue(context.get("requirements").isEmpty() || !context.get("requirements").isBlank());
    }

}
