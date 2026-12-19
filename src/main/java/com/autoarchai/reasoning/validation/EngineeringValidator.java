package com.autoarchai.reasoning.validation;

import com.autoarchai.dto.ParseResultDto;
import com.autoarchai.dto.RequirementDto;
import com.autoarchai.reasoning.entity.ObservationType;
import com.autoarchai.reasoning.entity.ReasoningObservation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@Slf4j
public class EngineeringValidator {

    private static final double MIN_CONFIDENCE_THRESHOLD = 0.1;
    private static final double MAX_CONFIDENCE = 1.0;

    private static final Set<String> VALID_REQUIREMENT_TYPES = Set.of(
            "FUNCTIONAL", "NON_FUNCTIONAL", "BUSINESS", "CONSTRAINT",
            "EXTERNAL_INTERFACE", "PERFORMANCE", "SECURITY", "USABILITY",
            "RELIABILITY", "MAINTENANCE", "PORTABILITY"
    );

    public boolean validate(List<ReasoningObservation> observations, ParseResultDto parseResult) {
        if (observations == null || observations.isEmpty()) {
            log.warn("No observations to validate");
            return false;
        }

        boolean allValid = true;

        for (ReasoningObservation obs : observations) {
            boolean valid = validateObservation(obs, parseResult);
            if (!valid) {
                log.warn("Observation failed validation: {} - {}", obs.getObservationType(), obs.getTitle());
                allValid = false;
            }
        }

        log.info("Engineering validation: {}/{} observations passed", 
                observations.stream().filter(o -> validateObservation(o, parseResult)).count(),
                observations.size());

        return allValid;
    }

    private boolean validateObservation(ReasoningObservation obs, ParseResultDto parseResult) {
        if (obs.getObservationType() == null) {
            return false;
        }

        if (obs.getConfidence() == null || obs.getConfidence() < MIN_CONFIDENCE_THRESHOLD
                || obs.getConfidence() > MAX_CONFIDENCE) {
            return false;
        }

        if (obs.getTitle() == null || obs.getTitle().isBlank()) {
            return false;
        }

        if (obs.getDescription() == null || obs.getDescription().isBlank()) {
            return false;
        }

        if (obs.getReason() == null || obs.getReason().isBlank()) {
            return false;
        }

        if (obs.getEvidence() == null || obs.getEvidence().isBlank()) {
            return false;
        }

        if (!validateAgainstKnownRequirements(obs, parseResult.requirements())) {
            return false;
        }

        return true;
    }

    private boolean validateAgainstKnownRequirements(
            ReasoningObservation obs, List<RequirementDto> requirements) {

        if (obs.getSupportingRequirementIds() == null || obs.getSupportingRequirementIds().length == 0) {
            return obs.getObservationType() == ObservationType.COMPLETENESS_GAP
                    || obs.getObservationType() == ObservationType.MISSING_REQUIREMENT;
        }

        Set<UUID> validIds = requirements.stream()
                .map(RequirementDto::id)
                .collect(Collectors.toSet());

        for (UUID id : obs.getSupportingRequirementIds()) {
            if (id != null && !validIds.contains(id)) {
                log.debug("Observation references unknown requirement ID: {}", id);
                return false;
            }
        }

        return true;
    }

    private boolean validateAgainstKnownRelationships(
            ReasoningObservation obs, List<RequirementDto> requirements) {

        if (obs.getObservationType() == ObservationType.CROSS_REFERENCE_ISSUE
                || obs.getObservationType() == ObservationType.INCONSISTENT_REQUIREMENT) {

            if (obs.getSupportingRequirementIds() == null
                    || obs.getSupportingRequirementIds().length < 2) {
                return false;
            }
        }

        return true;
    }

}
