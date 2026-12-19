package com.autoarchai.decision.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "decision_history")
@EntityListeners(org.springframework.data.jpa.domain.support.AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DecisionHistoryEntry {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "decision_id", nullable = false)
    private String decisionId;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "snapshot", nullable = false, columnDefinition = "jsonb")
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.JSON)
    private String snapshot;

    @Enumerated(EnumType.STRING)
    @Column(name = "change_type", nullable = false)
    private ChangeType changeType;

    @Column(name = "created_at", nullable = false, updatable = false)
    @org.springframework.data.annotation.CreatedDate
    private LocalDateTime createdAt;

    public enum ChangeType {
        CREATED,
        UPDATED,
        SUPERSEDED,
        REJECTED,
        ACCEPTED,
        DEPRECATED
    }
}
