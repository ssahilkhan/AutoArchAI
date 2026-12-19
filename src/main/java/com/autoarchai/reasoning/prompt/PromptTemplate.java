package com.autoarchai.reasoning.prompt;

import lombok.Builder;

import java.util.Map;

@Builder
public record PromptTemplate(
        String id,
        String version,
        String systemPrompt,
        String userPromptTemplate,
        String description,
        Map<String, String> requiredVariables
) {

    public String renderUserPrompt(Map<String, String> variables) {
        String result = userPromptTemplate;
        for (var entry : variables.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return result;
    }

    public void validate(Map<String, String> variables) {
        for (String required : requiredVariables.keySet()) {
            if (!variables.containsKey(required) || variables.get(required) == null) {
                throw new IllegalArgumentException(
                        "Missing required variable '" + required + "' for prompt template '" + id + "'");
            }
        }
    }

}
