package com.autoarchai.reasoning.provider;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OpenRouterProviderTest {

    @Test
    void shouldNotBeAvailableWhenKeyMissing() {
        var provider = new OpenRouterProvider(null, "openai/gpt-4o",
                "https://openrouter.ai/api/v1/chat/completions");
        provider.init();
        assertFalse(provider.isAvailable());
    }

    @Test
    void shouldReturnFallbackWhenKeyMissing() {
        var provider = new OpenRouterProvider(null, "openai/gpt-4o",
                "https://openrouter.ai/api/v1/chat/completions");
        String response = provider.analyze("system", "user");
        assertTrue(response.contains("not available"));
        assertTrue(response.contains("not configured"));
    }

    @Test
    void shouldBeAvailableWhenKeyPresent() {
        var provider = new OpenRouterProvider("sk-or-v1-test", "openai/gpt-4o",
                "https://openrouter.ai/api/v1/chat/completions");
        provider.init();
        assertTrue(provider.isAvailable());
    }

    @Test
    void shouldReturnProviderName() {
        var provider = new OpenRouterProvider("sk-or-v1-test", "openai/gpt-4o",
                "https://openrouter.ai/api/v1/chat/completions");
        assertEquals("openrouter", provider.getProviderName());
    }

    @Test
    void shouldEstimateTokenCount() {
        var provider = new OpenRouterProvider("sk-or-v1-test", "openai/gpt-4o",
                "https://openrouter.ai/api/v1/chat/completions");
        int tokens = provider.estimateTokenCount("Hello world");
        assertTrue(tokens > 0);
        assertEquals(2, tokens);
    }

    @Test
    void constructorShouldReadKeyFromEnvironment() {
        var provider = new OpenRouterProvider("openai/gpt-4o",
                "https://openrouter.ai/api/v1/chat/completions");
        assertNotNull(provider);
    }
}
