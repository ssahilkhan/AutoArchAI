package com.autoarchai.avce.repository;

import com.autoarchai.avce.entity.ArchitectureSmell;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ArchitectureSmellRepository extends JpaRepository<ArchitectureSmell, UUID> {

    List<ArchitectureSmell> findByReportIdOrderByCreatedAtDesc(UUID reportId);

    List<ArchitectureSmell> findByReportIdAndSmellType(UUID reportId, com.autoarchai.avce.entity.SmellType smellType);

    long countByReportId(UUID reportId);
}
