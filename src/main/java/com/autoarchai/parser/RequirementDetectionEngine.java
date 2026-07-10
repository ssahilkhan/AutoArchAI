package com.autoarchai.parser;

import com.autoarchai.dto.RequirementSectionDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class RequirementDetectionEngine {

    private static final Pattern SENTENCE_SPLIT = Pattern.compile("(?<=[.!?])\\s+");
    private static final Pattern WORD_SPLIT = Pattern.compile("\\W+");

    private final RequirementKeywordDictionary dictionary;

    public RequirementDetectionEngine(RequirementKeywordDictionary dictionary) {
        this.dictionary = dictionary;
    }

    public List<RawRequirement> detectRequirements(String text, List<RequirementSectionDto> sections) {
        List<RawRequirement> requirements = new ArrayList<>();
        String[] lines = text.split("\n", -1);
        int currentSectionIndex = -1;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;

            currentSectionIndex = updateCurrentSection(sections, currentSectionIndex, i);
            UUID sectionId = currentSectionIndex >= 0 ? sections.get(currentSectionIndex).id() : null;

            List<String> sentences = splitSentences(line);
            for (String sentence : sentences) {
                if (sentence.length() < 10) continue;
                if (startsWithSectionNumber(sentence)) continue;
                if (isTableOfContentsLine(sentence)) continue;

                Map<String, List<String>> matches = findKeywordMatches(sentence);
                if (!matches.isEmpty()) {
                    int pageNumber = i / 50 + 1;
                    String title = buildRequirementTitle(sentence);
                    requirements.add(new RawRequirement(
                            UUID.randomUUID(),
                            sectionId,
                            title,
                            sentence,
                            pageNumber,
                            i + 1,
                            matches
                    ));
                }
            }
        }

        return mergeAdjacentRequirements(requirements);
    }

    private int updateCurrentSection(List<RequirementSectionDto> sections, int currentIndex, int lineNumber) {
        int page = lineNumber / 50 + 1;
        for (int i = 0; i < sections.size(); i++) {
            var s = sections.get(i);
            if (s.startPage() != null && s.startPage() <= page) {
                if (i + 1 >= sections.size() || sections.get(i + 1).startPage() == null || sections.get(i + 1).startPage() > page) {
                    return i;
                }
            }
        }
        return currentIndex;
    }

    private List<String> splitSentences(String text) {
        return Arrays.stream(SENTENCE_SPLIT.split(text))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private boolean startsWithSectionNumber(String sentence) {
        return sentence.matches("^\\d+(\\.\\d+)*\\s.*");
    }

    private boolean isTableOfContentsLine(String sentence) {
        String lower = sentence.toLowerCase();
        return lower.startsWith("table of contents") || lower.startsWith("list of")
                || lower.matches("^[ivxlcdm]+\\.\\s+.*") || lower.matches("^\\d+\\.\\s+.*");
    }

    Map<String, List<String>> findKeywordMatches(String sentence) {
        String lower = sentence.toLowerCase();
        Map<String, List<com.autoarchai.entity.RequirementType>> indicators = dictionary.getIndicators();
        Map<String, List<String>> result = new java.util.HashMap<>();
        for (var entry : indicators.entrySet()) {
            if (containsWord(lower, entry.getKey())) {
                result.put(entry.getKey(), entry.getValue().stream().map(Enum::name).toList());
            }
        }
        return result;
    }

    private boolean containsWord(String text, String word) {
        return WORD_SPLIT.splitAsStream(text)
                .anyMatch(w -> w.equals(word));
    }

    private String buildRequirementTitle(String sentence) {
        if (sentence.length() <= 80) return sentence;
        return sentence.substring(0, 77) + "...";
    }

    private List<RawRequirement> mergeAdjacentRequirements(List<RawRequirement> requirements) {
        if (requirements.isEmpty()) return requirements;
        List<RawRequirement> merged = new ArrayList<>();
        RawRequirement current = requirements.getFirst();
        for (int i = 1; i < requirements.size(); i++) {
            RawRequirement next = requirements.get(i);
            boolean sameSection = current.sectionId() == null && next.sectionId() == null
                    || current.sectionId() != null && current.sectionId().equals(next.sectionId());
            if (next.lineNumber() - current.lineNumber() <= 1 && sameSection) {
                Map<String, List<String>> combined = new java.util.HashMap<>(current.keywordMatches());
                next.keywordMatches().forEach((k, v) -> combined.merge(k, v, (a, b) -> a));
                current = new RawRequirement(
                        current.id(), current.sectionId(),
                        current.title(), current.fullText() + " " + next.fullText(),
                        current.pageNumber(), current.lineNumber(), combined
                );
            } else {
                merged.add(current);
                current = next;
            }
        }
        merged.add(current);
        return merged;
    }

    public record RawRequirement(
            UUID id,
            UUID sectionId,
            String title,
            String fullText,
            int pageNumber,
            int lineNumber,
            Map<String, List<String>> keywordMatches
    ) {}
}
