package com.autoarchai.avce.repository;

import com.autoarchai.avce.entity.ValidationReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ValidationReportRepository extends JpaRepository<ValidationReport, UUID> {

    List<ValidationReport> findByProjectIdOrderByCreatedAtDesc(UUID projectId);

    List<ValidationReport> findByModelIdOrderByCreatedAtDesc(UUID modelId);

    @Query("SELECT vr FROM ValidationReport vr WHERE vr.projectId = :projectId AND vr.isValid = :isValid ORDER BY vr.createdAt DESC")
    List<ValidationReport> findByProjectIdAndIsValid(@Param("projectId") UUID projectId, @Param("isValid") Boolean isValid);

    @Query("SELECT vr FROM ValidationReport vr WHERE vr.projectId = :projectId ORDER BY vr.createdAt DESC LIMIT 1")
    ValidationReport findLatestByProjectId(@Param("projectId") UUID projectId);
}
