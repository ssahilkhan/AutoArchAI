package com.autoarchai.itre.engine;

import com.autoarchai.itre.dto.CompatibilityCheckResultDto;
import com.autoarchai.itre.entity.RecommendationAlternative;
import com.autoarchai.itre.entity.TechnologyRecommendation;
import com.autoarchai.itre.entity.enums.CompatibilityStatus;
import com.autoarchai.itre.knowledge.TechnologyEntry;
import com.autoarchai.itre.knowledge.TechnologyKnowledgeBase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Component("itreCompatibilityEngine")
@RequiredArgsConstructor
@Slf4j
public class CompatibilityEngine {

    private final TechnologyKnowledgeBase knowledgeBase;

    public CompatibilityCheckResultDto checkCompatibility(
            List<TechnologyRecommendation> recommendations,
            List<RecommendationAlternative> alternatives) {

        List<String> allTechNames = new ArrayList<>();
        for (TechnologyRecommendation rec : recommendations) {
            allTechNames.add(rec.getTechnologyName());
        }
        for (RecommendationAlternative alt : alternatives) {
            if (!allTechNames.contains(alt.getTechnologyName())) {
                allTechNames.add(alt.getTechnologyName());
            }
        }

        List<CompatibilityCheckResultDto.CompatibilityDetail> details = new ArrayList<>();
        List<String> recs = new ArrayList<>();
        int compatible = 0, incompatible = 0, warning = 0;

        for (int i = 0; i < allTechNames.size(); i++) {
            for (int j = i + 1; j < allTechNames.size(); j++) {
                String tech1 = allTechNames.get(i);
                String tech2 = allTechNames.get(j);

                CompatibilityCheckResultDto.CompatibilityDetail detail = checkPair(tech1, tech2);
                details.add(detail);

                switch (detail.status()) {
                    case COMPATIBLE -> compatible++;
                    case INCOMPATIBLE -> {
                        incompatible++;
                        recs.add("Consider replacing " + tech1 + " or " + tech2 + " due to: " + detail.issue());
                    }
                    case WARNING -> {
                        warning++;
                        recs.add("Review compatibility between " + tech1 + " and " + tech2 + ": " + detail.issue());
                    }
                    default -> {}
                }
            }
        }

        CompatibilityStatus overall = incompatible > 0 ? CompatibilityStatus.INCOMPATIBLE :
                                       warning > 0 ? CompatibilityStatus.WARNING : CompatibilityStatus.COMPATIBLE;

        return CompatibilityCheckResultDto.builder()
                .overallStatus(overall)
                .compatiblePairs(compatible)
                .incompatiblePairs(incompatible)
                .warningPairs(warning)
                .details(details)
                .recommendations(recs)
                .build();
    }

    private CompatibilityCheckResultDto.CompatibilityDetail checkPair(String tech1Name, String tech2Name) {
        TechnologyEntry entry1 = findEntryByName(tech1Name);
        TechnologyEntry entry2 = findEntryByName(tech2Name);

        if (entry1 == null || entry2 == null) {
            return CompatibilityCheckResultDto.CompatibilityDetail.builder()
                    .technology1(tech1Name).technology2(tech2Name)
                    .status(CompatibilityStatus.UNKNOWN)
                    .issue("One or both technologies not found in knowledge base")
                    .resolution("Verify technology names are correct")
                    .build();
        }

        if (entry1.knownIncompatibilities().contains(entry2.id()) ||
            entry2.knownIncompatibilities().contains(entry1.id())) {
            return CompatibilityCheckResultDto.CompatibilityDetail.builder()
                    .technology1(tech1Name).technology2(tech2Name)
                    .status(CompatibilityStatus.INCOMPATIBLE)
                    .issue("Known incompatibility between " + tech1Name + " and " + tech2Name)
                    .resolution("Choose one technology or find an alternative combination")
                    .build();
        }

        if (entry1.category() == entry2.category() && !entry1.id().equals(entry2.id())) {
            return CompatibilityCheckResultDto.CompatibilityDetail.builder()
                    .technology1(tech1Name).technology2(tech2Name)
                    .status(CompatibilityStatus.WARNING)
                    .issue("Both technologies are in the same category: " + entry1.category())
                    .resolution("Consider choosing only one technology per category")
                    .build();
        }

        return CompatibilityCheckResultDto.CompatibilityDetail.builder()
                .technology1(tech1Name).technology2(tech2Name)
                .status(CompatibilityStatus.COMPATIBLE)
                .issue(null)
                .resolution(null)
                .build();
    }

    private TechnologyEntry findEntryByName(String name) {
        return knowledgeBase.searchByName(name).stream().findFirst().orElse(null);
    }
}
