package com.autoarchai.itre.entity;

import com.autoarchai.itre.entity.enums.TechnologyCategory;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "recommendation_alternatives")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationAlternative {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "recommendation_id", nullable = false)
    private UUID recommendationId;

    @Column(name = "technology_name", nullable = false)
    private String technologyName;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, columnDefinition = "technology_category_itre")
    private TechnologyCategory category;

    @Column(name = "rank", nullable = false)
    @Builder.Default
    private Integer rank = 1;

    @Column(name = "pros", columnDefinition = "TEXT")
    private String pros;

    @Column(name = "cons", columnDefinition = "TEXT")
    private String cons;

    @Column(name = "trade_offs", columnDefinition = "TEXT")
    private String tradeOffs;

    @Column(name = "when_to_choose", columnDefinition = "TEXT")
    private String whenToChoose;

    @Column(name = "confidence")
    @Builder.Default
    private Double confidence = 0.0;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
