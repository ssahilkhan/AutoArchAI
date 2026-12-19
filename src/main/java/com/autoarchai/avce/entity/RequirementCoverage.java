package com.autoarchai.avce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "requirement_coverage")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequirementCoverage {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "report_id", nullable = false)
    private UUID reportId;

    @Column(name = "requirement_id", nullable = false)
    private String requirementId;

    @Column(name = "requirement_title", columnDefinition = "TEXT")
    private String requirementTitle;

    @Column(name = "is_covered", nullable = false)
    @Builder.Default
    private Boolean isCovered = false;

    @Column(name = "covered_by_decisions", columnDefinition = "TEXT")
    private String coveredByDecisions;

    @Column(name = "covered_by_elements", columnDefinition = "TEXT")
    private String coveredByElements;

    @Column(name = "covered_by_technologies", columnDefinition = "TEXT")
    private String coveredByTechnologies;

    @Column(name = "coverage_gaps", columnDefinition = "TEXT")
    private String coverageGaps;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
