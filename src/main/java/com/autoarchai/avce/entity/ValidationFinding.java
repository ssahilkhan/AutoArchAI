package com.autoarchai.avce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "validation_findings")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationFinding {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "report_id", nullable = false)
    private UUID reportId;

    @Column(name = "finding_id", nullable = false)
    private String findingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, columnDefinition = "finding_severity_avce")
    private FindingSeverity severity;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, columnDefinition = "validation_category_avce")
    private ValidationCategory category;

    @Column(name = "rule_id")
    private String ruleId;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "affected_components", columnDefinition = "TEXT")
    private String affectedComponents;

    @Column(name = "evidence", columnDefinition = "TEXT")
    private String evidence;

    @Column(name = "recommended_fix", columnDefinition = "TEXT")
    private String recommendedFix;

    @Column(name = "confidence")
    @Builder.Default
    private Double confidence = 1.0;

    @Column(name = "element_id")
    private UUID elementId;

    @Column(name = "relationship_id")
    private UUID relationshipId;

    @Enumerated(EnumType.STRING)
    @Column(name = "rule_category", columnDefinition = "rule_category_avce")
    private RuleCategory ruleCategory;

    @Column(name = "requirement_ids", columnDefinition = "TEXT")
    private String requirementIds;

    @Column(name = "decision_ids", columnDefinition = "TEXT")
    private String decisionIds;

    @Column(name = "element_ids", columnDefinition = "TEXT")
    private String elementIds;

    @Column(name = "technology_recommendation_ids", columnDefinition = "TEXT")
    private String technologyRecommendationIds;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
