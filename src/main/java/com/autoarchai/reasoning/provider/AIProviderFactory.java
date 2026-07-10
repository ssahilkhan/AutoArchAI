package com.autoarchai.reasoning.provider;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class AIProviderFactory {

    private final Map<String, AIProvider> providerMap;

    public AIProviderFactory(List<AIProvider> providers) {
        this.providerMap = providers.stream()
                .collect(Collectors.toMap(
                        AIProvider::getProviderName,
                        Function.identity()
                ));
    }

    public AIProvider getProvider(String name) {
        AIProvider provider = providerMap.get(name.toLowerCase());
        if (provider == null) {
            throw new IllegalArgumentException("Unknown AI provider: " + name
                    + ". Available: " + providerMap.keySet());
        }
        if (!provider.isAvailable()) {
            throw new IllegalStateException("AI provider '" + name + "' is not available");
        }
        return provider;
    }

    public AIProvider getDefaultProvider() {
        Optional<AIProvider> available = providerMap.values().stream()
                .filter(AIProvider::isAvailable)
                .findFirst();
        return available.orElseGet(() -> providerMap.get("mock"));
    }

    public List<String> getAvailableProviders() {
        return providerMap.values().stream()
                .filter(AIProvider::isAvailable)
                .map(AIProvider::getProviderName)
                .toList();
    }

    public List<String> getAllProviders() {
        return providerMap.keySet().stream().sorted().toList();
    }

}
