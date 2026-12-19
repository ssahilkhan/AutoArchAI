package com.autoarchai.decision.repository;

import com.autoarchai.decision.entity.ArchitectureDecision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ArchitectureDecisionRepository extends JpaRepository<ArchitectureDecision, UUID> {

    List<ArchitectureDecision> findByProjectIdOrderByCreatedAtDesc(UUID projectId);

    Optional<ArchitectureDecision> findByDecisionIdAndProjectId(String decisionId, UUID projectId);

    Optional<ArchitectureDecision> findTopByDecisionIdOrderByVersionDesc(String decisionId);

    List<ArchitectureDecision> findByProjectIdAndSupersededByIsNullOrderByCreatedAtDesc(UUID projectId);

    List<ArchitectureDecision> findByDecisionIdOrderByVersionAsc(String decisionId);
}
