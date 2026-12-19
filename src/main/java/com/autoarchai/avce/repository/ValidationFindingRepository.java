package com.autoarchai.avce.repository;

import com.autoarchai.avce.entity.ValidationFinding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ValidationFindingRepository extends JpaRepository<ValidationFinding, UUID> {

    List<ValidationFinding> findByReportIdOrderByCreatedAtDesc(UUID reportId);

    List<ValidationFinding> findByReportIdAndSeverity(UUID reportId, com.autoarchai.avce.entity.FindingSeverity severity);

    List<ValidationFinding> findByReportIdAndCategory(UUID reportId, com.autoarchai.avce.entity.ValidationCategory category);

    long countByReportId(UUID reportId);

    long countByReportIdAndSeverity(UUID reportId, com.autoarchai.avce.entity.FindingSeverity severity);
}
