package com.autoarchai.parser;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class KeywordExtractor {

    private static final Set<String> STOP_WORDS = Set.of(
            "the", "a", "an", "is", "are", "was", "were", "be", "been", "being",
            "have", "has", "had", "do", "does", "did", "will", "would", "could",
            "should", "may", "might", "shall", "must", "can", "this", "that",
            "these", "those", "it", "its", "they", "them", "their", "we", "our",
            "you", "your", "he", "she", "him", "her", "his", "not", "no", "nor",
            "and", "or", "but", "if", "then", "else", "when", "where", "why",
            "how", "which", "who", "whom", "what", "all", "each", "every", "both",
            "few", "more", "most", "some", "any", "none", "such", "only", "own",
            "same", "so", "than", "too", "very", "just", "because", "as", "until",
            "while", "of", "at", "by", "for", "with", "about", "against", "between",
            "into", "through", "during", "before", "after", "above", "below",
            "to", "from", "up", "down", "in", "out", "on", "off", "over", "under",
            "again", "further", "once", "here", "there", "also", "well", "back",
            "within", "without", "upon", "per", "via", "among", "throughout"
    );

    private static final Set<String> EXCLUDED_WORDS = Set.of(
            "system", "application", "software", "user", "data", "information",
            "shall", "must", "should", "may", "will", "can", "would", "could",
            "shall not", "must not", "should not", "able", "used", "using",
            "following", "according", "based", "defined", "described", "specified",
            "required", "provided", "including", "related", "regarding",
            "section", "chapter", "appendix", "figure", "table", "page",
            "number", "type", "set", "example", "note", "see", "refer", "etc"
    );

    public List<KeywordEntry> extractKeywords(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        String[] words = lower.split("\\W+");

        Map<String, Integer> frequency = new HashMap<>();
        for (String word : words) {
            if (word.length() < 3) continue;
            if (STOP_WORDS.contains(word)) continue;
            if (EXCLUDED_WORDS.contains(word)) continue;
            frequency.merge(word, 1, Integer::sum);
        }

        int totalWords = frequency.values().stream().mapToInt(Integer::intValue).sum();
        if (totalWords == 0) return Collections.emptyList();

        Map<String, Double> weighted = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : frequency.entrySet()) {
            double tf = (double) entry.getValue() / totalWords;
            double lengthBonus = Math.min(1.0, entry.getKey().length() / 12.0);
            double weight = tf * 10.0 * (1.0 + lengthBonus);
            weighted.put(entry.getKey(), Math.round(weight * 100.0) / 100.0);
        }

        return weighted.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(10)
                .map(e -> new KeywordEntry(e.getKey(), e.getValue()))
                .toList();
    }

    public record KeywordEntry(String keyword, double weight) {}
}
