package com.autoarchai.avce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "risk_assessments")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskAssessment {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "report_id", nullable = false)
    private UUID reportId;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_category", nullable = false, columnDefinition = "risk_category_avce")
    private RiskCategory riskCategory;

    @Column(name = "risk_score", nullable = false)
    @Builder.Default
    private Double riskScore = 0.0;

    @Column(name = "impact", nullable = false)
    @Builder.Default
    private Double impact = 0.0;

    @Column(name = "likelihood", nullable = false)
    @Builder.Default
    private Double likelihood = 0.0;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "mitigation", columnDefinition = "TEXT")
    private String mitigation;

    @Column(name = "affected_components", columnDefinition = "TEXT")
    private String affectedComponents;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
