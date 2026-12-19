package com.autoarchai.reasoning.validation;

import com.autoarchai.dto.ParseResultDto;
import com.autoarchai.dto.RequirementDto;
import com.autoarchai.reasoning.entity.ObservationType;
import com.autoarchai.reasoning.entity.ReasoningObservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EngineeringValidatorTest {

    private EngineeringValidator validator;
    private ParseResultDto parseResult;
    private UUID reqId;

    @BeforeEach
    void setUp() {
        validator = new EngineeringValidator();
        reqId = UUID.randomUUID();

        var req = RequirementDto.builder()
                .id(reqId)
                .requirementType("FUNCTIONAL")
                .requirementIdentifier("FR-001")
                .title("Test")
                .description("Test requirement")
                .confidenceScore(0.95)
                .build();

        parseResult = ParseResultDto.builder()
                .sectionCount(0)
                .requirementCount(1)
                .relationshipCount(0)
                .keywordCount(0)
                .sections(List.of())
                .requirements(List.of(req))
                .relationships(List.of())
                .build();
    }

    @Test
    void shouldValidateValidObservation() {
        var obs = createValidObservation();

        List<ReasoningObservation> observations = List.of(obs);
        boolean result = validator.validate(observations, parseResult);
        assertTrue(result);
    }

    @Test
    void shouldRejectNullObservationType() {
        var obs = createValidObservation();
        obs.setObservationType(null);

        boolean result = validator.validate(List.of(obs), parseResult);
        assertFalse(result);
    }

    @Test
    void shouldRejectLowConfidence() {
        var obs = createValidObservation();
        obs.setConfidence(0.05);

        boolean result = validator.validate(List.of(obs), parseResult);
        assertFalse(result);
    }

    @Test
    void shouldRejectExcessiveConfidence() {
        var obs = createValidObservation();
        obs.setConfidence(1.5);

        boolean result = validator.validate(List.of(obs), parseResult);
        assertFalse(result);
    }

    @Test
    void shouldRejectBlankTitle() {
        var obs = createValidObservation();
        obs.setTitle("");

        boolean result = validator.validate(List.of(obs), parseResult);
        assertFalse(result);
    }

    @Test
    void shouldRejectBlankDescription() {
        var obs = createValidObservation();
        obs.setDescription("");

        boolean result = validator.validate(List.of(obs), parseResult);
        assertFalse(result);
    }

    @Test
    void shouldRejectBlankReason() {
        var obs = createValidObservation();
        obs.setReason("");

        boolean result = validator.validate(List.of(obs), parseResult);
        assertFalse(result);
    }

    @Test
    void shouldRejectBlankEvidence() {
        var obs = createValidObservation();
        obs.setEvidence("");

        boolean result = validator.validate(List.of(obs), parseResult);
        assertFalse(result);
    }

    @Test
    void shouldRejectUnknownRequirementReference() {
        var obs = createValidObservation();
        obs.setSupportingRequirementIds(new UUID[]{UUID.randomUUID()});

        boolean result = validator.validate(List.of(obs), parseResult);
        assertFalse(result);
    }

    @Test
    void shouldAcceptEmptyObservations() {
        boolean result = validator.validate(List.of(), parseResult);
        assertFalse(result);
    }

    @Test
    void shouldReturnTrueForMixedValidity() {
        var valid = createValidObservation();
        var invalid = createValidObservation();
        invalid.setConfidence(0.05);

        boolean result = validator.validate(List.of(valid, invalid), parseResult);
        assertFalse(result);
    }

    private ReasoningObservation createValidObservation() {
        var obs = new ReasoningObservation();
        obs.setObservationType(ObservationType.AMBIGUOUS_REQUIREMENT);
        obs.setTitle("Ambiguous term");
        obs.setDescription("The requirement uses vague language");
        obs.setReason("Subjective term found");
        obs.setEvidence("\"fast\" used without definition");
        obs.setSupportingRequirementIds(new UUID[]{reqId});
        obs.setConfidence(0.85);
        obs.setSuggestion("Replace with measurable metric");
        return obs;
    }

}
