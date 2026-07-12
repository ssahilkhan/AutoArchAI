package com.autoarchai.decision.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "architecture_decisions")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArchitectureDecision {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "decision_id", nullable = false)
    private String decisionId;

    @Column(name = "decision_name", nullable = false)
    private String decisionName;

    @Column(name = "reason", columnDefinition = "TEXT", nullable = false)
    private String reason;

    @Column(name = "supporting_requirements", columnDefinition = "TEXT")
    private String supportingRequirements;

    @Column(name = "supporting_rules", columnDefinition = "TEXT")
    private String supportingRules;

    @Column(name = "supporting_ai_observation", columnDefinition = "TEXT")
    private String supportingAiObservation;

    @Column(name = "confidence", nullable = false)
    private Double confidence;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, columnDefinition = "decision_priority")
    private DecisionPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "decision_status")
    @Builder.Default
    private DecisionStatus status = DecisionStatus.PROPOSED;

    @Column(name = "conflict_resolution_note", columnDefinition = "TEXT")
    private String conflictResolutionNote;

    @Column(name = "version", nullable = false)
    @Builder.Default
    private Integer version = 1;

    @Column(name = "superseded_by")
    private UUID supersededBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
