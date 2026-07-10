package com.autoarchai.reasoning.provider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AIProviderFactoryTest {

    private AIProviderFactory factory;

    @BeforeEach
    void setUp() {
        MockAIProvider mockProvider = new MockAIProvider();
        mockProvider.init();
        factory = new AIProviderFactory(List.of(mockProvider));
    }

    @Test
    void shouldReturnMockProvider() {
        AIProvider provider = factory.getProvider("mock");
        assertNotNull(provider);
        assertEquals("mock", provider.getProviderName());
    }

    @Test
    void shouldReturnDefaultProvider() {
        AIProvider provider = factory.getDefaultProvider();
        assertNotNull(provider);
        assertTrue(provider.isAvailable());
    }

    @Test
    void shouldThrowForUnknownProvider() {
        assertThrows(IllegalArgumentException.class, () -> factory.getProvider("nonexistent"));
    }

    @Test
    void shouldListAvailableProviders() {
        List<String> available = factory.getAvailableProviders();
        assertFalse(available.isEmpty());
        assertTrue(available.contains("mock"));
    }

    @Test
    void shouldListAllProviders() {
        List<String> all = factory.getAllProviders();
        assertFalse(all.isEmpty());
    }

}
