package com.autoarchai.repository;

import com.autoarchai.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

    List<Document> findByProjectIdOrderByCreatedAtDesc(UUID projectId);

    Optional<Document> findByIdAndProjectId(UUID id, UUID projectId);

    boolean existsByProjectIdAndChecksumSha256(UUID projectId, String checksumSha256);

    long countByProjectId(UUID projectId);

}
