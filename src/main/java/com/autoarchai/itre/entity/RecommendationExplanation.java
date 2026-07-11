package com.autoarchai.itre.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "recommendation_explanations")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationExplanation {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "recommendation_id", nullable = false, unique = true)
    private UUID recommendationId;

    @Column(name = "why", nullable = false, columnDefinition = "TEXT")
    private String why;

    @Column(name = "why_not", columnDefinition = "TEXT")
    private String whyNot;

    @Column(name = "evidence", columnDefinition = "TEXT")
    private String evidence;

    @Column(name = "trade_offs", columnDefinition = "TEXT")
    private String tradeOffs;

    @Column(name = "architecture_references", columnDefinition = "TEXT")
    private String architectureReferences;

    @Column(name = "engineering_rules", columnDefinition = "TEXT")
    private String engineeringRules;

    @Column(name = "ai_consulted", nullable = false)
    @Builder.Default
    private Boolean aiConsulted = false;

    @Column(name = "ai_recommendation", columnDefinition = "TEXT")
    private String aiRecommendation;

    @Column(name = "rule_ai_agreement", nullable = false)
    @Builder.Default
    private Boolean ruleAiAgreement = false;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
