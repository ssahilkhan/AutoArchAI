package com.autoarchai.reasoning.context;

import com.autoarchai.dto.ParseResultDto;
import com.autoarchai.dto.RequirementDto;
import com.autoarchai.dto.RequirementRelationshipDto;
import com.autoarchai.dto.RequirementSectionDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class ContextBuilder {

    private static final int MAX_CONTEXT_CHARS = 8000;
    private static final int MAX_REQUIREMENTS_IN_CONTEXT = 100;

    public Map<String, String> buildAnalysisContext(ParseResultDto parseResult) {
        Map<String, String> context = new HashMap<>();

        String sectionContext = buildSectionContext(parseResult.sections());
        String requirements = buildRequirementsContext(parseResult.requirements());
        String relationships = buildRelationshipsContext(parseResult.relationships());
        String additionalContext = buildAdditionalContext(parseResult);

        context.put("sectionContext", truncate(sectionContext, 2000));
        context.put("requirements", truncate(requirements, MAX_CONTEXT_CHARS));
        context.put("relationships", truncate(relationships, 2000));
        context.put("additionalContext", truncate(additionalContext, 2000));

        return context;
    }

    public Map<String, String> buildCrossReferenceContext(
            List<RequirementDto> requirements, List<RequirementRelationshipDto> relationships) {
        Map<String, String> context = new HashMap<>();

        String reqContext = requirements.stream()
                .limit(MAX_REQUIREMENTS_IN_CONTEXT)
                .map(r -> String.format("[%s] %s: %s (Type: %s, Priority: %s)",
                        r.requirementIdentifier(), r.title(), r.description(),
                        r.requirementType(), r.priority() != null ? r.priority() : "NONE"))
                .collect(Collectors.joining("\n"));

        String relContext = relationships.stream()
                .map(r -> String.format("%s --[%s]--> %s",
                        r.sourceRequirementIdentifier(), r.relationshipType(),
                        r.targetRequirementIdentifier()))
                .collect(Collectors.joining("\n"));

        context.put("requirements", truncate(reqContext, MAX_CONTEXT_CHARS));
        context.put("relationships", truncate(relContext, 2000));

        return context;
    }

    public Map<String, String> buildConsistencyContext(
            List<RequirementDto> requirements, Map<String, List<String>> keywordsByRequirement) {
        Map<String, String> context = new HashMap<>();

        String reqContext = requirements.stream()
                .limit(MAX_REQUIREMENTS_IN_CONTEXT)
                .map(r -> String.format("[%s] %s (Section: %s, Keywords: %s)",
                        r.requirementIdentifier(), r.description(),
                        r.sectionId() != null ? r.sectionId().toString() : "NONE",
                        keywordsByRequirement.getOrDefault(r.requirementIdentifier(), List.of())))
                .collect(Collectors.joining("\n"));

        String kwContext = keywordsByRequirement.entrySet().stream()
                .limit(50)
                .map(e -> String.format("%s: [%s]", e.getKey(), String.join(", ", e.getValue())))
                .collect(Collectors.joining("\n"));

        context.put("requirements", truncate(reqContext, MAX_CONTEXT_CHARS));
        context.put("keywords", truncate(kwContext, 2000));

        return context;
    }

    public Map<String, String> buildCompletenessContext(
            ParseResultDto parseResult, String domainContext) {
        Map<String, String> context = new HashMap<>();

        Map<String, Long> typeCount = parseResult.requirements().stream()
                .collect(Collectors.groupingBy(RequirementDto::requirementType, Collectors.counting()));

        String typeContext = typeCount.entrySet().stream()
                .map(e -> String.format("%s: %d requirements", e.getKey(), e.getValue()))
                .collect(Collectors.joining("\n"));

        String sectionContext = parseResult.sections().stream()
                .map(s -> String.format("Section %s: %s (Level %d)",
                        s.sectionNumber(), s.sectionTitle(), s.sectionLevel()))
                .collect(Collectors.joining("\n"));

        context.put("requirementTypes", truncate(typeContext, 1000));
        context.put("requirementsBySection", truncate(sectionContext, 2000));
        context.put("domainContext", truncate(domainContext != null ? domainContext : "General software system", 2000));

        return context;
    }

    public int estimateTokenUsage(Map<String, String> context) {
        int totalChars = context.values().stream()
                .mapToInt(String::length)
                .sum();
        return (int) (totalChars / 4.0);
    }

    private String buildSectionContext(List<RequirementSectionDto> sections) {
        return sections.stream()
                .map(s -> String.format("Section %s (Level %d): %s",
                        s.sectionNumber(), s.sectionLevel(), s.sectionTitle()))
                .collect(Collectors.joining("\n"));
    }

    private String buildRequirementsContext(List<RequirementDto> requirements) {
        return requirements.stream()
                .limit(MAX_REQUIREMENTS_IN_CONTEXT)
                .map(r -> {
                    StringBuilder sb = new StringBuilder();
                    sb.append(String.format("[%s] %s%n", r.requirementIdentifier(), r.title()));
                    sb.append(String.format("  Type: %s | Priority: %s | Confidence: %.2f%n",
                            r.requirementType(),
                            r.priority() != null ? r.priority() : "NONE",
                            r.confidenceScore() != null ? r.confidenceScore() : 0.0));
                    sb.append(String.format("  Description: %s%n", r.description()));
                    return sb.toString();
                })
                .collect(Collectors.joining("\n"));
    }

    private String buildRelationshipsContext(List<RequirementRelationshipDto> relationships) {
        return relationships.stream()
                .map(r -> String.format("%s --[%s]--> %s",
                        r.sourceRequirementIdentifier(), r.relationshipType(),
                        r.targetRequirementIdentifier()))
                .collect(Collectors.joining("\n"));
    }

    private String buildAdditionalContext(ParseResultDto parseResult) {
        return String.format("Document contains %d sections, %d requirements, %d relationships, %d keywords.",
                parseResult.sectionCount(), parseResult.requirementCount(),
                parseResult.relationshipCount(), parseResult.keywordCount());
    }

    private String truncate(String text, int maxChars) {
        if (text.length() <= maxChars) {
            return text;
        }
        return text.substring(0, maxChars) + "\n...[truncated " + (text.length() - maxChars) + " chars]";
    }

}
