package com.autoarchai.reasoning.provider;

public interface AIProvider {

    String analyze(String systemPrompt, String userPrompt);

    boolean isAvailable();

    String getProviderName();

    int estimateTokenCount(String text);

}
