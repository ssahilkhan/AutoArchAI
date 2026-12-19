package com.autoarchai.avce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "technology_compatibility")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TechnologyCompatibility {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "report_id", nullable = false)
    private UUID reportId;

    @Column(name = "technology_a", nullable = false)
    private String technologyA;

    @Column(name = "technology_b", nullable = false)
    private String technologyB;

    @Column(name = "is_compatible", nullable = false)
    @Builder.Default
    private Boolean isCompatible = true;

    @Column(name = "compatibility_status", nullable = false)
    @Builder.Default
    private String compatibilityStatus = "COMPATIBLE";

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "recommendation", columnDefinition = "TEXT")
    private String recommendation;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
