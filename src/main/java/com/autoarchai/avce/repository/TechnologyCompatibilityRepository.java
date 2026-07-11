package com.autoarchai.avce.repository;

import com.autoarchai.avce.entity.TechnologyCompatibility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TechnologyCompatibilityRepository extends JpaRepository<TechnologyCompatibility, UUID> {

    List<TechnologyCompatibility> findByReportIdOrderByCreatedAtDesc(UUID reportId);

    List<TechnologyCompatibility> findByReportIdAndIsCompatible(UUID reportId, Boolean isCompatible);
}
