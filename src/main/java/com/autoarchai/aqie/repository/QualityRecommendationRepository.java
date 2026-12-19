package com.autoarchai.aqie.repository;

import com.autoarchai.aqie.entity.QualityRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QualityRecommendationRepository extends JpaRepository<QualityRecommendation, UUID> {

    List<QualityRecommendation> findByEvaluationIdOrderByCreatedAtDesc(UUID evaluationId);
}
