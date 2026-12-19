package com.autoarchai.aqie.repository;

import com.autoarchai.aqie.entity.QualityReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QualityReportRepository extends JpaRepository<QualityReport, UUID> {

    List<QualityReport> findByProjectIdOrderByCreatedAtDesc(UUID projectId);

    List<QualityReport> findByEvaluationId(UUID evaluationId);

    @Query("SELECT qr FROM QualityReport qr WHERE qr.projectId = :projectId ORDER BY qr.createdAt DESC LIMIT 1")
    QualityReport findLatestByProjectId(@Param("projectId") UUID projectId);
}
