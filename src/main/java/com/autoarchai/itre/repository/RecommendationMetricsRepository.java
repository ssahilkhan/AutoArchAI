package com.autoarchai.itre.repository;

import com.autoarchai.itre.entity.RecommendationMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RecommendationMetricsRepository extends JpaRepository<RecommendationMetrics, UUID> {

    List<RecommendationMetrics> findByProjectIdOrderByCreatedAtDesc(UUID projectId);

    RecommendationMetrics findTopByProjectIdOrderByCreatedAtDesc(UUID projectId);
}
