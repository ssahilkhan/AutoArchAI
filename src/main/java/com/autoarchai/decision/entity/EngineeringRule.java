package com.autoarchai.decision.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "engineering_rules")
@EntityListeners(org.springframework.data.jpa.domain.support.AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EngineeringRule {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "rule_id", nullable = false, unique = true)
    private String ruleId;

    @Column(name = "rule_group", nullable = false)
    private String ruleGroup;

    @Column(name = "priority", nullable = false)
    private Integer priority;

    @Column(name = "condition_expression", columnDefinition = "TEXT", nullable = false)
    private String conditionExpression;

    @Column(name = "recommendation", columnDefinition = "TEXT", nullable = false)
    private String recommendation;

    @Column(name = "rationale", columnDefinition = "TEXT")
    private String rationale;

    @Column(name = "enabled", nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    @org.springframework.data.annotation.CreatedDate
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @org.springframework.data.annotation.LastModifiedDate
    private LocalDateTime updatedAt;
}
