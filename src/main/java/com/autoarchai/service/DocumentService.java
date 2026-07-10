package com.autoarchai.service;

import com.autoarchai.dto.DocumentResponse;
import com.autoarchai.dto.DocumentResponse.DocumentMetadataDto;
import com.autoarchai.dto.DocumentResponse.DocumentVersionDto;
import com.autoarchai.dto.DocumentUploadResponse;
import com.autoarchai.entity.Document;
import com.autoarchai.entity.DocumentMetadata;
import com.autoarchai.entity.DocumentVersion;
import com.autoarchai.entity.ProcessingStatus;
import com.autoarchai.entity.UploadStatus;
import com.autoarchai.entity.User;
import com.autoarchai.exception.DocumentNotFoundException;
import com.autoarchai.exception.DuplicateDocumentException;
import com.autoarchai.exception.ProjectNotFoundException;
import com.autoarchai.exception.UnauthorizedProjectAccessException;
import com.autoarchai.exception.UserNotFoundException;
import com.autoarchai.repository.DocumentMetadataRepository;
import com.autoarchai.repository.DocumentRepository;
import com.autoarchai.repository.DocumentVersionRepository;
import com.autoarchai.repository.ProjectRepository;
import com.autoarchai.repository.UserRepository;
import com.autoarchai.storage.StorageService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    private final DocumentRepository documentRepository;
    private final DocumentVersionRepository documentVersionRepository;
    private final DocumentMetadataRepository documentMetadataRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final StorageService storageService;
    private final DocumentValidatorService documentValidator;
    private final MetadataExtractionService metadataExtraction;

    @Transactional
    public DocumentUploadResponse uploadDocument(UUID projectId, MultipartFile file, UUID userId) {
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

        if (!project.getOwner().getId().equals(userId)) {
            throw new UnauthorizedProjectAccessException(projectId, userId);
        }

        documentValidator.validate(file);

        byte[] content = readContent(file);
        String checksumSha256 = sha256(content);
        String extension = documentValidator.getExtension(file.getOriginalFilename());

        if (documentRepository.existsByProjectIdAndChecksumSha256(projectId, checksumSha256)) {
            throw new DuplicateDocumentException(checksumSha256, file.getOriginalFilename());
        }

        String storedFilename = generateStoredFilename(projectId, extension);
        String storagePath = storageService.store(new java.io.ByteArrayInputStream(content), storedFilename, content.length);

        Document document = Document.builder()
                .project(project)
                .originalFilename(file.getOriginalFilename())
                .storedFilename(storedFilename)
                .fileExtension(extension)
                .mimeType(file.getContentType())
                .fileSize((long) content.length)
                .uploadStatus(UploadStatus.VALIDATING)
                .checksumSha256(checksumSha256)
                .build();
        document = documentRepository.save(document);

        DocumentMetadataDto metadataDto = metadataExtraction.extract(content, extension, content.length);

        int versionNumber = 1;

        DocumentVersion version = DocumentVersion.builder()
                .document(document)
                .versionNumber(versionNumber)
                .storagePath(storagePath)
                .fileSize((long) content.length)
                .checksumSha256(checksumSha256)
                .uploadedBy(project.getOwner())
                .build();
        documentVersionRepository.save(version);

        document.setCurrentVersion(versionNumber);
        document.setUploadStatus(metadataDto.getProcessingStatus() == ProcessingStatus.COMPLETED
                ? UploadStatus.STORED : UploadStatus.FAILED);
        documentRepository.save(document);

        DocumentMetadata metadata = DocumentMetadata.builder()
                .document(document)
                .pageCount(metadataDto.getPageCount())
                .wordCount(metadataDto.getWordCount())
                .characterCount(metadataDto.getCharacterCount())
                .lineCount(metadataDto.getLineCount())
                .paragraphCount(metadataDto.getParagraphCount())
                .language(metadataDto.getLanguage())
                .encoding(metadataDto.getEncoding())
                .processingStatus(metadataDto.getProcessingStatus() != null
                        ? metadataDto.getProcessingStatus() : ProcessingStatus.FAILED)
                .build();
        documentMetadataRepository.save(metadata);

        log.info("Document uploaded: {} (v{}) for project {}", document.getOriginalFilename(), versionNumber, projectId);

        return DocumentUploadResponse.builder()
                .documentId(document.getId())
                .projectId(projectId)
                .originalFilename(document.getOriginalFilename())
                .fileExtension(extension)
                .fileSize(content.length)
                .checksumSha256(checksumSha256)
                .versionNumber(versionNumber)
                .status(document.getUploadStatus().name())
                .build();
    }

    public List<DocumentResponse> getProjectDocuments(UUID projectId, UUID userId) {
        verifyProjectOwnership(projectId, userId);
        return documentRepository.findByProjectIdOrderByCreatedAtDesc(projectId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public DocumentResponse getDocument(UUID documentId, UUID projectId, UUID userId) {
        verifyProjectOwnership(projectId, userId);
        Document document = documentRepository.findByIdAndProjectId(documentId, projectId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId, projectId));
        return toResponse(document);
    }

    public List<DocumentVersionDto> getDocumentVersions(UUID documentId, UUID projectId, UUID userId) {
        verifyProjectOwnership(projectId, userId);
        Document document = documentRepository.findByIdAndProjectId(documentId, projectId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId, projectId));

        return documentVersionRepository.findByDocumentIdOrderByVersionNumberAsc(document.getId())
                .stream()
                .map(v -> DocumentVersionDto.builder()
                        .versionNumber(v.getVersionNumber())
                        .fileSize(v.getFileSize())
                        .checksumSha256(v.getChecksumSha256())
                        .uploadedBy(v.getUploadedBy().getId())
                        .uploadedAt(v.getUploadedAt())
                        .build())
                .toList();
    }

    public Resource downloadDocument(UUID documentId, UUID projectId, UUID userId) {
        verifyProjectOwnership(projectId, userId);
        Document document = documentRepository.findByIdAndProjectId(documentId, projectId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId, projectId));

        DocumentVersion latestVersion = documentVersionRepository
                .findTopByDocumentIdOrderByVersionNumberDesc(document.getId())
                .orElseThrow(() -> new DocumentNotFoundException(documentId));

        return storageService.loadAsResource(latestVersion.getStoragePath());
    }

    public Resource downloadDocumentVersion(UUID documentId, UUID projectId, Integer versionNumber, UUID userId) {
        verifyProjectOwnership(projectId, userId);
        Document document = documentRepository.findByIdAndProjectId(documentId, projectId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId, projectId));

        DocumentVersion version = documentVersionRepository
                .findByDocumentIdOrderByVersionNumberAsc(document.getId())
                .stream()
                .filter(v -> v.getVersionNumber().equals(versionNumber))
                .findFirst()
                .orElseThrow(() -> new DocumentNotFoundException(documentId));

        return storageService.loadAsResource(version.getStoragePath());
    }

    @Transactional
    public void deleteDocument(UUID documentId, UUID projectId, UUID userId) {
        verifyProjectOwnership(projectId, userId);
        Document document = documentRepository.findByIdAndProjectId(documentId, projectId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId, projectId));

        documentMetadataRepository.findByDocumentId(document.getId())
                .ifPresent(documentMetadataRepository::delete);

        List<DocumentVersion> versions = documentVersionRepository
                .findByDocumentIdOrderByVersionNumberAsc(document.getId());

        for (DocumentVersion version : versions) {
            storageService.delete(version.getStoragePath());
        }

        documentVersionRepository.deleteAll(versions);

        documentRepository.delete(document);
        log.info("Document deleted: {} from project {}", document.getOriginalFilename(), projectId);
    }

    private void verifyProjectOwnership(UUID projectId, UUID userId) {
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

        if (!project.getOwner().getId().equals(userId)) {
            throw new UnauthorizedProjectAccessException(projectId, userId);
        }
    }

    private DocumentResponse toResponse(Document doc) {
        DocumentMetadataDto metadataDto = null;
        documentMetadataRepository.findByDocumentId(doc.getId()).ifPresent(m -> {
            m.getProcessingStatus(); // ensure loaded
        });

        var metadata = documentMetadataRepository.findByDocumentId(doc.getId()).orElse(null);
        if (metadata != null) {
            metadataDto = DocumentMetadataDto.builder()
                    .pageCount(metadata.getPageCount())
                    .wordCount(metadata.getWordCount())
                    .characterCount(metadata.getCharacterCount())
                    .lineCount(metadata.getLineCount())
                    .paragraphCount(metadata.getParagraphCount())
                    .language(metadata.getLanguage())
                    .encoding(metadata.getEncoding())
                    .processingStatus(metadata.getProcessingStatus())
                    .build();
        }

        var versions = documentVersionRepository.findByDocumentIdOrderByVersionNumberAsc(doc.getId())
                .stream()
                .map(v -> DocumentVersionDto.builder()
                        .versionNumber(v.getVersionNumber())
                        .fileSize(v.getFileSize())
                        .checksumSha256(v.getChecksumSha256())
                        .uploadedBy(v.getUploadedBy().getId())
                        .uploadedAt(v.getUploadedAt())
                        .build())
                .toList();

        return DocumentResponse.builder()
                .id(doc.getId())
                .projectId(doc.getProject().getId())
                .originalFilename(doc.getOriginalFilename())
                .fileExtension(doc.getFileExtension())
                .mimeType(doc.getMimeType())
                .fileSize(doc.getFileSize())
                .uploadStatus(doc.getUploadStatus())
                .currentVersion(doc.getCurrentVersion())
                .checksumSha256(doc.getChecksumSha256())
                .metadata(metadataDto)
                .versions(versions)
                .createdAt(doc.getCreatedAt())
                .updatedAt(doc.getUpdatedAt())
                .build();
    }

    private byte[] readContent(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (Exception e) {
            throw new RuntimeException("Failed to read uploaded file", e);
        }
    }

    private String sha256(byte[] content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content);
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    private String generateStoredFilename(UUID projectId, String extension) {
        return projectId + "/" + UUID.randomUUID() + "." + extension;
    }

}
