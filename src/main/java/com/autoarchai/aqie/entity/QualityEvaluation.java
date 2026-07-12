package com.autoarchai.aqie.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "quality_evaluations")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityEvaluation {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "validation_report_id")
    private UUID validationReportId;

    @Column(name = "architecture_model_id")
    private UUID architectureModelId;

    @Column(name = "technology_recommendation_version")
    private String technologyRecommendationVersion;

    @Column(name = "architecture_version")
    private String architectureVersion;

    @Enumerated(EnumType.STRING)
    @Column(name = "evaluation_status", nullable = false, columnDefinition = "evaluation_status_aqie")
    @Builder.Default
    private EvaluationStatus evaluationStatus = EvaluationStatus.RUNNING;

    @Column(name = "overall_quality_score")
    @Builder.Default
    private Double overallQualityScore = 0.0;

    @Column(name = "total_dimensions_evaluated", nullable = false)
    @Builder.Default
    private Integer totalDimensionsEvaluated = 0;

    @Column(name = "total_recommendations", nullable = false)
    @Builder.Default
    private Integer totalRecommendations = 0;

    @Column(name = "total_debt_items", nullable = false)
    @Builder.Default
    private Integer totalDebtItems = 0;

    @Column(name = "execution_time_ms")
    @Builder.Default
    private Long executionTimeMs = 0L;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
