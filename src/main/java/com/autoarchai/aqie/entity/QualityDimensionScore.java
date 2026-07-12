package com.autoarchai.aqie.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "quality_dimension_scores")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityDimensionScore {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "evaluation_id", nullable = false)
    private UUID evaluationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "dimension", nullable = false, columnDefinition = "quality_dimension_aqie")
    private QualityDimension dimension;

    @Column(name = "raw_score", nullable = false)
    @Builder.Default
    private Double rawScore = 0.0;

    @Column(name = "weighted_score", nullable = false)
    @Builder.Default
    private Double weightedScore = 0.0;

    @Column(name = "weight", nullable = false)
    @Builder.Default
    private Double weight = 1.0;

    @Column(name = "evidence", columnDefinition = "TEXT")
    private String evidence;

    @Column(name = "rule_references", columnDefinition = "TEXT")
    private String ruleReferences;

    @Column(name = "validation_references", columnDefinition = "TEXT")
    private String validationReferences;

    @Column(name = "technology_references", columnDefinition = "TEXT")
    private String technologyReferences;

    @Column(name = "architecture_references", columnDefinition = "TEXT")
    private String architectureReferences;

    @Column(name = "confidence", nullable = false)
    @Builder.Default
    private Double confidence = 0.0;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
