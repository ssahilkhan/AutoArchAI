package com.autoarchai.itre.engine;

import com.autoarchai.itre.entity.RecommendationHistory;
import com.autoarchai.itre.entity.TechnologyRecommendation;
import com.autoarchai.itre.entity.enums.ChangeType;
import com.autoarchai.itre.repository.RecommendationHistoryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("itreHistoryTracker")
@RequiredArgsConstructor
@Slf4j
public class RecommendationHistoryTracker {

    private final RecommendationHistoryRepository historyRepository;
    private final ObjectMapper objectMapper;

    public void trackCreation(TechnologyRecommendation rec) {
        saveHistory(rec, ChangeType.CREATED);
    }

    public void trackUpdate(TechnologyRecommendation rec) {
        saveHistory(rec, ChangeType.UPDATED);
    }

    public void trackSuperseded(TechnologyRecommendation rec) {
        saveHistory(rec, ChangeType.SUPERSEDED);
    }

    public void trackAccepted(TechnologyRecommendation rec) {
        saveHistory(rec, ChangeType.ACCEPTED);
    }

    public void trackRejected(TechnologyRecommendation rec) {
        saveHistory(rec, ChangeType.REJECTED);
    }

    private void saveHistory(TechnologyRecommendation rec, ChangeType changeType) {
        try {
            String snapshot = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(rec);

            RecommendationHistory history = RecommendationHistory.builder()
                    .projectId(rec.getProjectId())
                    .recommendationId(rec.getId())
                    .version(rec.getVersion())
                    .technologyName(rec.getTechnologyName())
                    .category(rec.getCategory())
                    .snapshot(snapshot)
                    .changeType(changeType)
                    .build();

            historyRepository.save(history);
            log.debug("Tracked {} for recommendation {} version {}", changeType, rec.getId(), rec.getVersion());
        } catch (Exception e) {
            log.error("Failed to track history for recommendation {}", rec.getId(), e);
        }
    }
}
