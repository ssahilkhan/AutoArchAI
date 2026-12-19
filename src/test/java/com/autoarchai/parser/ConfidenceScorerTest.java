package com.autoarchai.parser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ConfidenceScorerTest {

    private ConfidenceScorer scorer;

    @BeforeEach
    void setUp() {
        scorer = new ConfidenceScorer();
    }

    @Test
    void highConfidenceForStrongRequirement() {
        double score = scorer.calculate(
                "The system shall authenticate users using JWT tokens.",
                "Authentication",
                1,
                List.of("shall", "authenticate"),
                false
        );
        assertThat(score).isGreaterThan(50.0);
    }

    @Test
    void lowerConfidenceForWeakRequirement() {
        double score = scorer.calculate(
                "may optionally provide some functionality.",
                "General",
                5,
                List.of("may"),
                false
        );
        assertThat(score).isLessThan(60.0);
    }

    @Test
    void scoreInRangeZeroToHundred() {
        double score = scorer.calculate(
                "The system shall do X.",
                "Requirements",
                1,
                List.of("shall"),
                false
        );
        assertThat(score).isBetween(0.0, 100.0);
    }
}
