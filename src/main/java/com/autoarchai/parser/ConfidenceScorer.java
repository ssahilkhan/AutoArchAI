package com.autoarchai.parser;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import static java.util.List.of;

@Component
public class ConfidenceScorer {

    private static final Pattern HAS_SUBJECT = Pattern.compile(
            "(?:The\\s+)?(?:system|application|software|module|component|user|admin|interface)\\s+",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern COMPLETE_SENTENCE = Pattern.compile(
            "^[A-Z].*[.!?]$", Pattern.DOTALL
    );
    private static final List<String> STRONG_INDICATORS = List.of("shall", "must");
    private static final List<String> WEAK_INDICATORS = List.of("may", "might", "could", "optionally");
    private static final Pattern ACTION_VERB_PATTERN = Pattern.compile(
            "\\b(?:create|generate|provide|display|send|calculate|process|store|retrieve|" +
            "update|delete|validate|verify|authenticate|authorize|notify|track|record)\\b",
            Pattern.CASE_INSENSITIVE
    );

    public double calculate(String text, String sectionTitle, int pageNumber,
                            List<String> matchedKeywords, boolean hasAdjacentRequirement) {
        double score = 0.0;

        score += evaluateHeadingQuality() * 0.15;
        score += evaluateSentenceStructure(text) * 0.25;
        score += evaluateKeywordStrength(matchedKeywords) * 0.25;
        score += evaluateRequirementIndicators(text) * 0.20;
        score += evaluateSectionConsistency(sectionTitle, hasAdjacentRequirement) * 0.15;

        return Math.min(100.0, Math.round(score * 100.0));
    }

    private double evaluateHeadingQuality() {
        return 1.0;
    }

    private double evaluateSentenceStructure(String text) {
        double score = 0.0;

        if (COMPLETE_SENTENCE.matcher(text.trim()).matches()) {
            score += 40.0;
        }

        if (HAS_SUBJECT.matcher(text).find()) {
            score += 30.0;
        }

        if (ACTION_VERB_PATTERN.matcher(text).find()) {
            score += 30.0;
        }

        return Math.min(100.0, score) / 100.0;
    }

    private double evaluateKeywordStrength(List<String> matchedKeywords) {
        if (matchedKeywords == null || matchedKeywords.isEmpty()) return 0.0;

        long strongCount = matchedKeywords.stream()
                .filter(k -> STRONG_INDICATORS.contains(k.toLowerCase(Locale.ROOT)))
                .count();
        long weakCount = matchedKeywords.stream()
                .filter(k -> WEAK_INDICATORS.contains(k.toLowerCase(Locale.ROOT)))
                .count();

        if (strongCount > 0) return 1.0;
        if (weakCount > 0) return 0.4;
        return 0.6;
    }

    private double evaluateRequirementIndicators(String text) {
        String lower = text.toLowerCase(Locale.ROOT);

        if (containsAny(lower, STRONG_INDICATORS)) return 1.0;
        if (containsAny(lower, WEAK_INDICATORS)) return 0.5;
        if (containsAny(lower, List.of("will", "should"))) return 0.7;
        if (containsAny(lower, List.of("required", "support", "allow", "provide"))) return 0.6;

        return 0.3;
    }

    private double evaluateSectionConsistency(String sectionTitle, boolean hasAdjacentRequirement) {
        double score = 50.0;

        if (sectionTitle != null && !sectionTitle.isBlank()) {
            score += 25.0;
        }

        if (hasAdjacentRequirement) {
            score += 25.0;
        }

        return score / 100.0;
    }

    private boolean containsAny(String text, List<String> keywords) {
        return keywords.stream().anyMatch(text::contains);
    }
}
