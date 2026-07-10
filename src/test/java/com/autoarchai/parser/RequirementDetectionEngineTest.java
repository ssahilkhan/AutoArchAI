package com.autoarchai.parser;

import com.autoarchai.dto.RequirementSectionDto;
import com.autoarchai.parser.RequirementDetectionEngine.RawRequirement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RequirementDetectionEngineTest {

    private RequirementDetectionEngine engine;

    @BeforeEach
    void setUp() {
        engine = new RequirementDetectionEngine(new RequirementKeywordDictionary());
    }

    @Test
    void detectsShallRequirement() {
        String text = "The system shall authenticate users before granting access.";
        List<RawRequirement> requirements = engine.detectRequirements(text, List.of());

        assertThat(requirements).hasSize(1);
        assertThat(requirements.getFirst().title()).contains("shall authenticate");
    }

    @Test
    void detectsMustRequirement() {
        String text = "All passwords must be encrypted using AES-256.";
        List<RawRequirement> requirements = engine.detectRequirements(text, List.of());

        assertThat(requirements).hasSize(1);
        assertThat(requirements.getFirst().title()).contains("must be encrypted");
    }

    @Test
    void detectsMultipleRequirements() {
        String text = """
                The system shall provide user authentication.
                
                The application must encrypt all data.
                
                The system should maintain audit logs.
                """;

        List<RawRequirement> requirements = engine.detectRequirements(text, List.of());

        assertThat(requirements).hasSize(3);
    }

    @Test
    void skipsShortSentences() {
        String text = "Hi. OK. The system shall do X.";
        List<RawRequirement> requirements = engine.detectRequirements(text, List.of());

        assertThat(requirements).hasSize(1);
    }

    @Test
    void skipsSectionNumberLines() {
        String text = "1. Introduction\nThe system shall do something.";
        List<RawRequirement> requirements = engine.detectRequirements(text, List.of());

        assertThat(requirements).hasSize(1);
    }

    @Test
    void detectsNoRequirementsWithoutIndicators() {
        String text = "This is a simple descriptive text without any requirement keywords.";
        List<RawRequirement> requirements = engine.detectRequirements(text, List.of());

        assertThat(requirements).isEmpty();
    }

    @Test
    void mergesAdjacentRequirements() {
        String text = "The system shall authenticate. The system shall authorize.";
        List<RawRequirement> requirements = engine.detectRequirements(text, List.of());

        assertThat(requirements).hasSize(1);
    }

    @Test
    void matchesKeywordCorrectly() {
        var matches = engine.findKeywordMatches("The system shall authenticate users.");
        assertThat(matches).containsKey("shall");
    }

    @Test
    void findsMultipleMatches() {
        var matches = engine.findKeywordMatches("The system shall authenticate and authorize.");
        assertThat(matches).containsKeys("shall", "authenticate", "authorize");
    }

    @Test
    void noMatchWithoutKeywords() {
        var matches = engine.findKeywordMatches("The system provides basic functionality.");
        assertThat(matches).isEmpty();
    }
}
