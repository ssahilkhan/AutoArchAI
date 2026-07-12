package com.autoarchai.avce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "validation_runs")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationRun {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "model_id", nullable = false)
    private UUID modelId;

    @Column(name = "architecture_version")
    private String architectureVersion;

    @Column(name = "recommendation_version")
    private String recommendationVersion;

    @Column(name = "validation_engine_version", nullable = false)
    @Builder.Default
    private String validationEngineVersion = "8.0.0";

    @Column(name = "execution_time_ms")
    @Builder.Default
    private Long executionTimeMs = 0L;

    @Column(name = "metrics", columnDefinition = "jsonb")
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.JSON)
    private String metrics;

    @Column(name = "finding_count", nullable = false)
    @Builder.Default
    private Integer findingCount = 0;

    @Column(name = "total_rules_evaluated")
    @Builder.Default
    private Integer totalRulesEvaluated = 0;

    @Column(name = "avg_rule_eval_time_ms")
    @Builder.Default
    private Double avgRuleEvalTimeMs = 0.0;

    @Column(name = "max_rule_eval_time_ms")
    @Builder.Default
    private Long maxRuleEvalTimeMs = 0L;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private ValidationRunStatus status = ValidationRunStatus.RUNNING;

    @Column(name = "report_id")
    private UUID reportId;

    @Column(name = "error_message")
    private String errorMessage;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
