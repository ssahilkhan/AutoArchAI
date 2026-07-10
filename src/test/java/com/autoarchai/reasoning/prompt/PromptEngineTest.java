package com.autoarchai.reasoning.prompt;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PromptEngineTest {

    private final PromptEngine promptEngine = new PromptEngine();

    @Test
    void shouldHaveDefaultTemplates() {
        var templates = promptEngine.getAllTemplates();
        assertFalse(templates.isEmpty());
        assertTrue(templates.size() >= 4);
    }

    @Test
    void shouldGetRequirementAnalysisTemplate() {
        PromptTemplate template = promptEngine.getTemplate("requirement-analysis");
        assertNotNull(template);
        assertEquals("requirement-analysis", template.id());
        assertNotNull(template.systemPrompt());
        assertNotNull(template.userPromptTemplate());
        assertFalse(template.requiredVariables().isEmpty());
    }

    @Test
    void shouldGetCrossReferenceTemplate() {
        PromptTemplate template = promptEngine.getTemplate("cross-reference-validation");
        assertNotNull(template);
        assertEquals("cross-reference-validation", template.id());
    }

    @Test
    void shouldGetConsistencyTemplate() {
        PromptTemplate template = promptEngine.getTemplate("consistency-check");
        assertNotNull(template);
        assertEquals("consistency-check", template.id());
    }

    @Test
    void shouldGetCompletenessTemplate() {
        PromptTemplate template = promptEngine.getTemplate("completeness-check");
        assertNotNull(template);
        assertEquals("completeness-check", template.id());
    }

    @Test
    void shouldThrowForUnknownTemplate() {
        assertThrows(IllegalArgumentException.class, () -> promptEngine.getTemplate("unknown-template"));
    }

    @Test
    void shouldRenderUserPrompt() {
        var variables = Map.of(
                "requirements", "FR-001: User shall log in",
                "sectionContext", "Section 1: Introduction",
                "additionalContext", "Test document"
        );
        String rendered = promptEngine.render("requirement-analysis", variables);
        assertNotNull(rendered);
        assertTrue(rendered.contains("FR-001: User shall log in"));
        assertTrue(rendered.contains("Section 1: Introduction"));
    }

    @Test
    void shouldThrowForMissingVariables() {
        assertThrows(IllegalArgumentException.class, () ->
                promptEngine.render("requirement-analysis", Map.of("requirements", "test")));
    }

    @Test
    void shouldReturnCurrentVersion() {
        assertNotNull(promptEngine.getCurrentVersion());
        assertFalse(promptEngine.getCurrentVersion().isEmpty());
    }

    @Test
    void shouldReturnVersionInfo() {
        PromptVersion info = promptEngine.getVersionInfo();
        assertNotNull(info);
        assertEquals("hrre-reasoning", info.id());
        assertNotNull(info.version());
        assertNotNull(info.created());
    }

    @Test
    void shouldGetSystemPrompt() {
        String systemPrompt = promptEngine.getSystemPrompt("requirement-analysis");
        assertNotNull(systemPrompt);
        assertTrue(systemPrompt.contains("requirements engineering"));
        assertTrue(systemPrompt.contains("JSON"));
    }

}
