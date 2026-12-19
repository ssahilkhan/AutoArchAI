package com.autoarchai.parser;

import com.autoarchai.entity.RelationshipType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class RelationshipBuilder {

    private static final Pattern USES_PATTERN = Pattern.compile(
            "using\\s+(?:the\\s+)?(\\w+(?:\\s+\\w+){0,3})", Pattern.CASE_INSENSITIVE
    );
    private static final Pattern DEPENDS_ON_PATTERN = Pattern.compile(
            "(?:depends?\\s+on|based\\s+on|rel(?:ies)?\\s+on)\\s+(?:the\\s+)?(\\w+(?:\\s+\\w+){0,3})",
            Pattern.CASE_INSENSITIVE
    );

    public List<RawRelationship> buildRelationships(
            List<ParserRequirement> requirements) {
        List<RawRelationship> relationships = new ArrayList<>();

        relationships.addAll(detectUsageRelationships(requirements));
        relationships.addAll(detectSharedKeywordRelationships(requirements));

        return relationships;
    }

    private List<RawRelationship> detectUsageRelationships(List<ParserRequirement> requirements) {
        List<RawRelationship> result = new ArrayList<>();
        for (ParserRequirement req : requirements) {
            String text = req.fullText();

            var usesMatcher = USES_PATTERN.matcher(text);
            while (usesMatcher.find()) {
                String targetPhrase = usesMatcher.group(1).toLowerCase(Locale.ROOT);
                ParserRequirement target = findRequirementByKeyword(requirements, targetPhrase);
                if (target != null && !target.id().equals(req.id())) {
                    result.add(new RawRelationship(UUID.randomUUID(), req.id(), target.id(), RelationshipType.USES));
                }
            }

            var dependsMatcher = DEPENDS_ON_PATTERN.matcher(text);
            while (dependsMatcher.find()) {
                String targetPhrase = dependsMatcher.group(1).toLowerCase(Locale.ROOT);
                ParserRequirement target = findRequirementByKeyword(requirements, targetPhrase);
                if (target != null && !target.id().equals(req.id())) {
                    result.add(new RawRelationship(UUID.randomUUID(), req.id(), target.id(), RelationshipType.DEPENDS_ON));
                }
            }
        }
        return result;
    }

    private List<RawRelationship> detectSharedKeywordRelationships(List<ParserRequirement> requirements) {
        List<RawRelationship> result = new ArrayList<>();
        for (int i = 0; i < requirements.size(); i++) {
            for (int j = i + 1; j < requirements.size(); j++) {
                ParserRequirement a = requirements.get(i);
                ParserRequirement b = requirements.get(j);
                List<String> shared = findSharedKeywords(a, b);
                if (shared.size() >= 2) {
                    result.add(new RawRelationship(UUID.randomUUID(), a.id(), b.id(), RelationshipType.RELATED_TO));
                }
            }
        }
        return result;
    }

    private List<String> findSharedKeywords(ParserRequirement a, ParserRequirement b) {
        var wordsA = new java.util.ArrayList<>(extractKeywords(a.fullText()));
        var wordsB = new java.util.ArrayList<>(extractKeywords(b.fullText()));
        wordsA.retainAll(wordsB);
        return wordsA.stream().filter(w -> w.length() > 3).toList();
    }

    private List<String> extractKeywords(String text) {
        return new java.util.ArrayList<>(List.of(text.toLowerCase(Locale.ROOT).split("\\W+")));
    }

    ParserRequirement findRequirementByKeyword(List<ParserRequirement> requirements, String phrase) {
        for (ParserRequirement req : requirements) {
            String lowerText = req.fullText().toLowerCase(Locale.ROOT);
            if (lowerText.contains(phrase) || req.title().toLowerCase(Locale.ROOT).contains(phrase)) {
                return req;
            }
        }
        return null;
    }

    public record RawRelationship(UUID id, UUID sourceId, UUID targetId, RelationshipType type) {}
}
