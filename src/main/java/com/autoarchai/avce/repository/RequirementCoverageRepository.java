package com.autoarchai.avce.repository;

import com.autoarchai.avce.entity.RequirementCoverage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RequirementCoverageRepository extends JpaRepository<RequirementCoverage, UUID> {

    List<RequirementCoverage> findByReportIdOrderByCreatedAtDesc(UUID reportId);

    List<RequirementCoverage> findByReportIdAndIsCovered(UUID reportId, Boolean isCovered);

    long countByReportIdAndIsCovered(UUID reportId, Boolean isCovered);
}
