package com.autoarchai.reasoning.provider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MockAIProviderTest {

    private MockAIProvider provider;

    @BeforeEach
    void setUp() {
        provider = new MockAIProvider();
        provider.init();
    }

    @Test
    void shouldBeAvailable() {
        assertTrue(provider.isAvailable());
    }

    @Test
    void shouldReturnProviderName() {
        assertEquals("mock", provider.getProviderName());
    }

    @Test
    void shouldReturnJsonResponse() {
        String response = provider.analyze("system prompt", "user prompt");
        assertNotNull(response);
        assertTrue(response.contains("observations"));
    }

    @Test
    void shouldIncludeObservationTypes() {
        String response = provider.analyze("system", "user");
        assertTrue(response.contains("MISSING_REQUIREMENT")
                || response.contains("AMBIGUOUS_REQUIREMENT")
                || response.contains("DUPLICATE_REQUIREMENT"));
        assertTrue(response.contains("COMPLETENESS_GAP"));
    }

    @Test
    void shouldEstimateTokenCount() {
        int tokens = provider.estimateTokenCount("Hello world this is a test");
        assertTrue(tokens > 0);
        assertEquals(6, tokens);
    }

}
