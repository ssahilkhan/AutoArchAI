package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.RequirementCoverageDto;
import com.autoarchai.decision.entity.ArchitectureDecision;
import com.autoarchai.itre.entity.TechnologyRecommendation;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component("avceCoverageAnalyzer")
@RequiredArgsConstructor
@Slf4j
public class DefaultCoverageAnalyzer implements CoverageAnalyzer {

    @Override
    public List<RequirementCoverageDto> analyzeCoverage(
            List<ArchitectureElement> elements,
            List<ArchitectureRelationship> relationships,
            List<ArchitectureDecision> decisions,
            List<TechnologyRecommendation> recommendations,
            List<String> requirementIds) {

        if (elements == null) elements = List.of();
        if (relationships == null) relationships = List.of();
        if (decisions == null) decisions = List.of();
        if (recommendations == null) recommendations = List.of();
        if (requirementIds == null || requirementIds.isEmpty()) return List.of();

        List<RequirementCoverageDto> results = new ArrayList<>();

        for (String requirementId : requirementIds) {
            results.add(analyzeRequirementCoverage(requirementId, elements, decisions, recommendations));
        }

        log.debug("Analyzed coverage for {} requirements: {} covered, {} uncovered",
                requirementIds.size(),
                results.stream().filter(RequirementCoverageDto::isCovered).count(),
                results.stream().filter(r -> !r.isCovered()).count());

        return results;
    }

    private RequirementCoverageDto analyzeRequirementCoverage(
            String requirementId,
            List<ArchitectureElement> elements,
            List<ArchitectureDecision> decisions,
            List<TechnologyRecommendation> recommendations) {

        List<String> coveredByElements = findCoveringElements(requirementId, elements);
        List<String> coveredByDecisions = findCoveringDecisions(requirementId, decisions);
        List<String> coveredByTechnologies = findCoveringTechnologies(requirementId, recommendations);

        boolean isCovered = !coveredByElements.isEmpty()
                || !coveredByDecisions.isEmpty()
                || !coveredByTechnologies.isEmpty();

        List<String> coverageGaps = new ArrayList<>();
        if (coveredByElements.isEmpty()) {
            coverageGaps.add("No architecture element covers this requirement");
        }
        if (coveredByDecisions.isEmpty()) {
            coverageGaps.add("No architecture decision covers this requirement");
        }
        if (coveredByTechnologies.isEmpty()) {
            coverageGaps.add("No technology recommendation covers this requirement");
        }

        return RequirementCoverageDto.builder()
                .requirementId(requirementId)
                .requirementTitle(requirementId)
                .isCovered(isCovered)
                .coveredByDecisions(coveredByDecisions)
                .coveredByElements(coveredByElements)
                .coveredByTechnologies(coveredByTechnologies)
                .coverageGaps(coverageGaps)
                .build();
    }

    private List<String> findCoveringElements(String requirementId, List<ArchitectureElement> elements) {
        return elements.stream()
                .filter(e -> e.getSourceRequirementId() != null)
                .filter(e -> parseCommaSeparated(e.getSourceRequirementId()).contains(requirementId))
                .map(ArchitectureElement::getName)
                .toList();
    }

    private List<String> findCoveringDecisions(String requirementId, List<ArchitectureDecision> decisions) {
        return decisions.stream()
                .filter(d -> d.getSupportingRequirements() != null)
                .filter(d -> parseCommaSeparated(d.getSupportingRequirements()).contains(requirementId))
                .map(ArchitectureDecision::getDecisionName)
                .toList();
    }

    private List<String> findCoveringTechnologies(String requirementId, List<TechnologyRecommendation> recommendations) {
        return recommendations.stream()
                .filter(r -> r.getSupportingRequirementIds() != null)
                .filter(r -> parseCommaSeparated(r.getSupportingRequirementIds()).contains(requirementId))
                .map(TechnologyRecommendation::getTechnologyName)
                .toList();
    }

    private List<String> parseCommaSeparated(String str) {
        if (str == null || str.isBlank()) {
            return List.of();
        }
        return Arrays.stream(str.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
