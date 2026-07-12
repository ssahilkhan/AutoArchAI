package com.autoarchai.itre.entity;

import com.autoarchai.itre.entity.enums.*;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "technology_recommendations")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TechnologyRecommendation {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "model_id", nullable = false)
    private UUID modelId;

    @Column(name = "technology_name", nullable = false)
    private String technologyName;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, columnDefinition = "technology_category_itre")
    private TechnologyCategory category;

    @Column(name = "reason", nullable = false, columnDefinition = "TEXT")
    private String reason;

    @Column(name = "confidence", nullable = false)
    @Builder.Default
    private Double confidence = 0.0;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, columnDefinition = "recommendation_priority_itre")
    @Builder.Default
    private RecommendationPriority priority = RecommendationPriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "recommendation_status_itre")
    @Builder.Default
    private RecommendationStatus status = RecommendationStatus.PROPOSED;

    @Column(name = "version", nullable = false)
    @Builder.Default
    private Integer version = 1;

    @Column(name = "superseded_by")
    private UUID supersededBy;

    @Column(name = "supporting_requirement_ids", columnDefinition = "TEXT")
    private String supportingRequirementIds;

    @Column(name = "supporting_decision_ids", columnDefinition = "TEXT")
    private String supportingDecisionIds;

    @Column(name = "supporting_element_ids", columnDefinition = "TEXT")
    private String supportingElementIds;

    @Column(name = "supporting_rule_ids", columnDefinition = "TEXT")
    private String supportingRuleIds;

    @Column(name = "supporting_ai_observation", columnDefinition = "TEXT")
    private String supportingAiObservation;

    @Column(name = "rule_match_score")
    @Builder.Default
    private Double ruleMatchScore = 0.0;

    @Column(name = "architecture_consistency_score")
    @Builder.Default
    private Double architectureConsistencyScore = 0.0;

    @Column(name = "requirement_confidence_score")
    @Builder.Default
    private Double requirementConfidenceScore = 0.0;

    @Column(name = "decision_confidence_score")
    @Builder.Default
    private Double decisionConfidenceScore = 0.0;

    @Column(name = "ai_agreement_score")
    @Builder.Default
    private Double aiAgreementScore = 0.0;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
