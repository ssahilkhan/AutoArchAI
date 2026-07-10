package com.autoarchai.reasoning.repository;

import com.autoarchai.reasoning.entity.ReasoningSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReasoningSessionRepository extends JpaRepository<ReasoningSession, UUID> {

    List<ReasoningSession> findByDocumentIdOrderByCreatedAtDesc(UUID documentId);

    List<ReasoningSession> findByProjectIdOrderByCreatedAtDesc(UUID projectId);

    List<ReasoningSession> findByDocumentIdAndProjectIdOrderByCreatedAtDesc(UUID documentId, UUID projectId);

    long countByDocumentId(UUID documentId);

}
