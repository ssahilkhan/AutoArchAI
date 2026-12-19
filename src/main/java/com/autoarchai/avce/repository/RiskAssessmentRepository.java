package com.autoarchai.avce.repository;

import com.autoarchai.avce.entity.RiskAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment, UUID> {

    List<RiskAssessment> findByReportIdOrderByCreatedAtDesc(UUID reportId);

    List<RiskAssessment> findByReportIdAndRiskCategory(UUID reportId, com.autoarchai.avce.entity.RiskCategory riskCategory);
}
