package com.autoarchai.decision.repository;

import com.autoarchai.decision.entity.DecisionHistoryEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DecisionHistoryRepository extends JpaRepository<DecisionHistoryEntry, UUID> {

    List<DecisionHistoryEntry> findByDecisionIdOrderByCreatedAtAsc(String decisionId);

    List<DecisionHistoryEntry> findByProjectIdOrderByCreatedAtAsc(UUID projectId);

    Optional<DecisionHistoryEntry> findTopByDecisionIdOrderByCreatedAtDesc(String decisionId);

    Optional<DecisionHistoryEntry> findTopByProjectIdOrderByCreatedAtDesc(UUID projectId);
}
