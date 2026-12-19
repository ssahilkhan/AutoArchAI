package com.autoarchai.aqie.repository;

import com.autoarchai.aqie.entity.QualityDimensionScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QualityDimensionScoreRepository extends JpaRepository<QualityDimensionScore, UUID> {

    List<QualityDimensionScore> findByEvaluationIdOrderByCreatedAtDesc(UUID evaluationId);
}
