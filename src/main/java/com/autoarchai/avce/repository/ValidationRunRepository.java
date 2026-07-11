package com.autoarchai.avce.repository;

import com.autoarchai.avce.entity.ValidationRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ValidationRunRepository extends JpaRepository<ValidationRun, UUID> {

    List<ValidationRun> findByProjectIdOrderByCreatedAtDesc(UUID projectId);

    List<ValidationRun> findByModelIdOrderByCreatedAtDesc(UUID modelId);

    @Query("SELECT vr FROM ValidationRun vr WHERE vr.projectId = :projectId AND vr.status = :status ORDER BY vr.createdAt DESC")
    List<ValidationRun> findByProjectIdAndStatus(@Param("projectId") UUID projectId, @Param("status") com.autoarchai.avce.entity.ValidationRunStatus status);

    @Query("SELECT vr FROM ValidationRun vr WHERE vr.projectId = :projectId ORDER BY vr.createdAt DESC LIMIT 1")
    ValidationRun findLatestByProjectId(@Param("projectId") UUID projectId);
}
