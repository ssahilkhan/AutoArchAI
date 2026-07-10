package com.autoarchai.reasoning.repository;

import com.autoarchai.reasoning.entity.ObservationType;
import com.autoarchai.reasoning.entity.ReasoningObservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReasoningObservationRepository extends JpaRepository<ReasoningObservation, UUID> {

    List<ReasoningObservation> findBySessionIdOrderByCreatedAtAsc(UUID sessionId);

    List<ReasoningObservation> findBySessionIdAndObservationTypeOrderByCreatedAtAsc(UUID sessionId, ObservationType type);

    long countBySessionId(UUID sessionId);

}
