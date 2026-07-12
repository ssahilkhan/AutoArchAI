package com.autoarchai.itre.entity;

import com.autoarchai.itre.entity.enums.ChangeType;
import com.autoarchai.itre.entity.enums.TechnologyCategory;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "recommendation_history")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationHistory {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "recommendation_id", nullable = false)
    private UUID recommendationId;

    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "technology_name", nullable = false)
    private String technologyName;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, columnDefinition = "technology_category_itre")
    private TechnologyCategory category;

    @Column(name = "snapshot", nullable = false, columnDefinition = "JSONB")
    private String snapshot;

    @Enumerated(EnumType.STRING)
    @Column(name = "change_type", nullable = false, columnDefinition = "change_type_itre")
    private ChangeType changeType;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
