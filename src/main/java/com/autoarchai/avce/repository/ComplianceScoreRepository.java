package com.autoarchai.avce.repository;

import com.autoarchai.avce.entity.ComplianceScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ComplianceScoreRepository extends JpaRepository<ComplianceScore, UUID> {

    List<ComplianceScore> findByReportIdOrderByCreatedAtDesc(UUID reportId);

    List<ComplianceScore> findByReportIdAndPrinciple(UUID reportId, com.autoarchai.avce.entity.CompliancePrinciple principle);
}
