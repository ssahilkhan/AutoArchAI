package com.autoarchai.aqie.repository;

import com.autoarchai.aqie.entity.QualityEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QualityEvaluationRepository extends JpaRepository<QualityEvaluation, UUID> {

    List<QualityEvaluation> findByProjectIdOrderByCreatedAtDesc(UUID projectId);

    @Query("SELECT qe FROM QualityEvaluation qe WHERE qe.projectId = :projectId ORDER BY qe.createdAt DESC LIMIT 1")
    QualityEvaluation findLatestByProjectId(@Param("projectId") UUID projectId);

    long countByProjectId(UUID projectId);

    long countByEvaluationStatus(com.autoarchai.aqie.entity.EvaluationStatus status);
}
