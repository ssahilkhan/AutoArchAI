package com.autoarchai.parser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KeywordExtractorTest {

    private KeywordExtractor extractor;

    @BeforeEach
    void setUp() {
        extractor = new KeywordExtractor();
    }

    @Test
    void extractsKeywordsFromRequirement() {
        String text = "The system shall authenticate users using JWT tokens and manage user sessions.";
        List<KeywordExtractor.KeywordEntry> keywords = extractor.extractKeywords(text);

        assertThat(keywords).isNotEmpty();
        assertThat(keywords.stream().map(KeywordExtractor.KeywordEntry::keyword))
                .contains("authenticate", "tokens", "sessions", "manage");
    }

    @Test
    void filtersStopWords() {
        String text = "The system shall provide a secure login mechanism.";
        List<KeywordExtractor.KeywordEntry> keywords = extractor.extractKeywords(text);

        assertThat(keywords.stream().map(KeywordExtractor.KeywordEntry::keyword))
                .doesNotContain("the", "a", "shall");
    }

    @Test
    void returnsWeightedKeywords() {
        String text = "login authenticate login authorize login";
        List<KeywordExtractor.KeywordEntry> keywords = extractor.extractKeywords(text);

        assertThat(keywords).isNotEmpty();
        assertThat(keywords.getFirst().weight()).isPositive();
    }

    @Test
    void returnsEmptyForTextWithoutKeywords() {
        List<KeywordExtractor.KeywordEntry> keywords = extractor.extractKeywords("a b c");
        assertThat(keywords).isEmpty();
    }

    @Test
    void limitsToTopKeywords() {
        String text = "authentication authorization encryption decryption logging auditing " +
                "caching validation verification notification synchronization";
        List<KeywordExtractor.KeywordEntry> keywords = extractor.extractKeywords(text);

        assertThat(keywords).hasSizeLessThanOrEqualTo(10);
    }
}
