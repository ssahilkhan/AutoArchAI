package com.autoarchai.aqie.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "quality_debt_items")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityDebtItem {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "evaluation_id", nullable = false)
    private UUID evaluationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "debt_category", nullable = false, columnDefinition = "debt_category_aqie")
    private DebtCategory debtCategory;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, columnDefinition = "debt_severity_aqie")
    @Builder.Default
    private DebtSeverity severity = DebtSeverity.MEDIUM;

    @Column(name = "impact", nullable = false)
    @Builder.Default
    private Double impact = 0.0;

    @Column(name = "estimated_effort_hours", nullable = false)
    @Builder.Default
    private Double estimatedEffortHours = 0.0;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, columnDefinition = "recommendation_priority_aqie")
    @Builder.Default
    private RecommendationPriority priority = RecommendationPriority.MEDIUM;

    @Column(name = "affected_components", columnDefinition = "TEXT")
    private String affectedComponents;

    @Column(name = "evidence", columnDefinition = "TEXT")
    private String evidence;

    @Column(name = "recommendation", columnDefinition = "TEXT")
    private String recommendation;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
