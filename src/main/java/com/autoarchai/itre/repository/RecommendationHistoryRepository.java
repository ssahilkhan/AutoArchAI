package com.autoarchai.itre.repository;

import com.autoarchai.itre.entity.RecommendationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RecommendationHistoryRepository extends JpaRepository<RecommendationHistory, UUID> {

    List<RecommendationHistory> findByProjectIdOrderByCreatedAtDesc(UUID projectId);

    List<RecommendationHistory> findByRecommendationIdOrderByVersionAsc(UUID recommendationId);

    List<RecommendationHistory> findByProjectIdAndRecommendationIdOrderByVersionAsc(UUID projectId, UUID recommendationId);
}
