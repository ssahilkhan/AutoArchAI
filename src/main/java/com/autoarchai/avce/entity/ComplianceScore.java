package com.autoarchai.avce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "validation_compliance_scores")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceScore {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "report_id", nullable = false)
    private UUID reportId;

    @Enumerated(EnumType.STRING)
    @Column(name = "principle", nullable = false, columnDefinition = "compliance_principle_avce")
    private CompliancePrinciple principle;

    @Column(name = "score", nullable = false)
    @Builder.Default
    private Double score = 0.0;

    @Column(name = "max_score", nullable = false)
    @Builder.Default
    private Double maxScore = 100.0;

    @Column(name = "total_rules", nullable = false)
    @Builder.Default
    private Integer totalRules = 0;

    @Column(name = "passed_rules", nullable = false)
    @Builder.Default
    private Integer passedRules = 0;

    @Column(name = "failed_rules", nullable = false)
    @Builder.Default
    private Integer failedRules = 0;

    @Column(name = "details", columnDefinition = "TEXT")
    private String details;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
