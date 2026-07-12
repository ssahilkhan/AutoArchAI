package com.autoarchai.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "architecture_relationships")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArchitectureRelationship {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "model_id", nullable = false)
    private UUID modelId;

    @Column(name = "source_element_id", nullable = false)
    private UUID sourceElementId;

    @Column(name = "target_element_id", nullable = false)
    private UUID targetElementId;

    @Enumerated(EnumType.STRING)
    @Column(name = "relationship_type", nullable = false, columnDefinition = "relationship_type_iame")
    private RelationshipType relationshipType;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_bidirectional", nullable = false)
    @Builder.Default
    private Boolean isBidirectional = false;

    @Column(name = "metadata", columnDefinition = "JSONB")
    private String metadata;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
