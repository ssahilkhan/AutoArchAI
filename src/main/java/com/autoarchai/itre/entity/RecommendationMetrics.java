package com.autoarchai.itre.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "recommendation_metrics")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationMetrics {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "recommendations_generated", nullable = false)
    @Builder.Default
    private Integer recommendationsGenerated = 0;

    @Column(name = "rules_triggered", nullable = false)
    @Builder.Default
    private Integer rulesTriggered = 0;

    @Column(name = "ai_suggestions_used", nullable = false)
    @Builder.Default
    private Integer aiSuggestionsUsed = 0;

    @Column(name = "alternatives_generated", nullable = false)
    @Builder.Default
    private Integer alternativesGenerated = 0;

    @Column(name = "compatibility_issues", nullable = false)
    @Builder.Default
    private Integer compatibilityIssues = 0;

    @Column(name = "average_confidence")
    @Builder.Default
    private Double averageConfidence = 0.0;

    @Column(name = "execution_time_ms")
    @Builder.Default
    private Long executionTimeMs = 0L;

    @Column(name = "architecture_model_version")
    private Integer architectureModelVersion;

    @Column(name = "decision_version")
    private Integer decisionVersion;

    @Column(name = "ai_provider")
    private String aiProvider;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
