package com.autoarchai.service;

import com.autoarchai.dto.ParseResultDto;
import com.autoarchai.dto.RequirementDto;
import com.autoarchai.dto.RequirementKeywordDto;
import com.autoarchai.dto.RequirementRelationshipDto;
import com.autoarchai.dto.RequirementSectionDto;
import com.autoarchai.entity.Document;
import com.autoarchai.entity.DocumentVersion;
import com.autoarchai.entity.Requirement;
import com.autoarchai.entity.RequirementKeyword;
import com.autoarchai.entity.RequirementRelationship;
import com.autoarchai.entity.RequirementSection;
import com.autoarchai.entity.RequirementStatus;
import com.autoarchai.exception.DocumentNotFoundException;
import com.autoarchai.exception.ProjectNotFoundException;
import com.autoarchai.exception.UnauthorizedProjectAccessException;
import com.autoarchai.parser.RequirementParser;
import com.autoarchai.repository.DocumentRepository;
import com.autoarchai.repository.DocumentVersionRepository;
import com.autoarchai.repository.ProjectRepository;
import com.autoarchai.repository.RequirementKeywordRepository;
import com.autoarchai.repository.RequirementRelationshipRepository;
import com.autoarchai.repository.RequirementRepository;
import com.autoarchai.repository.RequirementSectionRepository;
import com.autoarchai.storage.StorageService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RequirementService {

    private final RequirementParser requirementParser;
    private final RequirementRepository requirementRepository;
    private final RequirementSectionRepository sectionRepository;
    private final RequirementRelationshipRepository relationshipRepository;
    private final RequirementKeywordRepository keywordRepository;
    private final DocumentRepository documentRepository;
    private final DocumentVersionRepository documentVersionRepository;
    private final ProjectRepository projectRepository;
    private final StorageService storageService;

    public List<RequirementDto> getProjectRequirements(UUID projectId, UUID userId) {
        verifyProjectOwnership(projectId, userId);
        return requirementRepository.findByProjectId(projectId)
                .stream()
                .map(this::toRequirementDto)
                .toList();
    }

    public RequirementDto getRequirement(UUID requirementId, UUID userId) {
        Requirement requirement = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new RuntimeException("Requirement not found: " + requirementId));
        UUID projectId = requirement.getDocument().getProject().getId();
        verifyProjectOwnership(projectId, userId);
        return toRequirementDto(requirement);
    }

    public List<RequirementSectionDto> getDocumentSections(UUID documentId, UUID userId) {
        UUID projectId = getProjectIdForDocument(documentId);
        verifyProjectOwnership(projectId, userId);
        return sectionRepository.findByDocumentIdOrderBySectionLevelAscSectionNumberAsc(documentId)
                .stream()
                .map(this::toSectionDto)
                .toList();
    }

    public List<RequirementRelationshipDto> getDocumentRelationships(UUID documentId, UUID userId) {
        UUID projectId = getProjectIdForDocument(documentId);
        verifyProjectOwnership(projectId, userId);
        return relationshipRepository.findByDocumentId(documentId)
                .stream()
                .map(this::toRelationshipDto)
                .toList();
    }

    public List<RequirementKeywordDto> getDocumentKeywords(UUID documentId, UUID userId) {
        UUID projectId = getProjectIdForDocument(documentId);
        verifyProjectOwnership(projectId, userId);
        return keywordRepository.findByDocumentId(documentId)
                .stream()
                .map(this::toKeywordDto)
                .toList();
    }

    @Transactional
    public ParseResultDto parseDocument(UUID documentId, UUID userId) {
        UUID projectId = getProjectIdForDocument(documentId);
        verifyProjectOwnership(projectId, userId);

        Document document = documentRepository.findByIdAndProjectId(documentId, projectId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId, projectId));

        DocumentVersion latestVersion = documentVersionRepository
                .findTopByDocumentIdOrderByVersionNumberDesc(documentId)
                .orElseThrow(() -> new RuntimeException("No document versions found for document: " + documentId));

        byte[] content;
        try {
            content = storageService.loadAsResource(latestVersion.getStoragePath()).getInputStream().readAllBytes();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read document content", e);
        }

        ParseResultDto parseResult = requirementParser.parse(content, document.getFileExtension());

        clearExistingData(documentId);

        saveParseResult(document, parseResult);

        log.info("Document parsed: {} - {} requirements, {} sections, {}ms",
                document.getOriginalFilename(), parseResult.requirementCount(),
                parseResult.sectionCount(), parseResult.processingTimeMs());

        return parseResult;
    }

    @Transactional
    public void deleteDocumentRequirements(UUID documentId, UUID userId) {
        UUID projectId = getProjectIdForDocument(documentId);
        verifyProjectOwnership(projectId, userId);
        clearExistingData(documentId);
    }

    private UUID getProjectIdForDocument(UUID documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId));
        return document.getProject().getId();
    }

    private void clearExistingData(UUID documentId) {
        keywordRepository.deleteByDocumentId(documentId);
        relationshipRepository.deleteByDocumentId(documentId);
        requirementRepository.deleteByDocumentId(documentId);
        sectionRepository.deleteByDocumentId(documentId);
    }

    private void saveParseResult(Document document, ParseResultDto result) {
        Map<UUID, RequirementSection> sectionMap = new java.util.HashMap<>();
        for (RequirementSectionDto sectionDto : result.sections()) {
            RequirementSection section = RequirementSection.builder()
                    .document(document)
                    .sectionNumber(sectionDto.sectionNumber())
                    .sectionTitle(sectionDto.sectionTitle())
                    .sectionLevel(sectionDto.sectionLevel())
                    .startPage(sectionDto.startPage())
                    .endPage(sectionDto.endPage())
                    .build();

            if (sectionDto.parentSectionId() != null && sectionMap.containsKey(sectionDto.parentSectionId())) {
                section.setParentSection(sectionMap.get(sectionDto.parentSectionId()));
            }

            section = sectionRepository.save(section);
            sectionMap.put(sectionDto.id() != null ? sectionDto.id() : section.getId(), section);
        }

        for (RequirementDto reqDto : result.requirements()) {
            RequirementSection section = reqDto.sectionId() != null ? sectionMap.get(reqDto.sectionId()) : null;

            Requirement requirement = Requirement.builder()
                    .document(document)
                    .section(section)
                    .requirementType(com.autoarchai.entity.RequirementType.valueOf(reqDto.requirementType()))
                    .requirementIdentifier(reqDto.requirementIdentifier())
                    .title(reqDto.title())
                    .description(reqDto.description())
                    .confidenceScore(reqDto.confidenceScore())
                    .pageNumber(reqDto.pageNumber())
                    .lineNumber(reqDto.lineNumber())
                    .status(RequirementStatus.PARSED)
                    .build();

            requirement = requirementRepository.save(requirement);

            if (reqDto.keywords() != null) {
                for (RequirementKeywordDto kwDto : reqDto.keywords()) {
                    RequirementKeyword keyword = RequirementKeyword.builder()
                            .requirement(requirement)
                            .keyword(kwDto.keyword())
                            .weight(kwDto.weight())
                            .build();
                    keywordRepository.save(keyword);
                }
            }
        }

        for (RequirementRelationshipDto relDto : result.relationships()) {
            requirementRepository.findById(relDto.sourceRequirementId()).ifPresent(source ->
                requirementRepository.findById(relDto.targetRequirementId()).ifPresent(target -> {
                    RequirementRelationship rel = RequirementRelationship.builder()
                            .sourceRequirement(source)
                            .targetRequirement(target)
                            .relationshipType(com.autoarchai.entity.RelationshipType.valueOf(relDto.relationshipType()))
                            .build();
                    relationshipRepository.save(rel);
                })
            );
        }
    }

    private RequirementDto toRequirementDto(Requirement req) {
        List<RequirementKeywordDto> keywords = keywordRepository.findByRequirementId(req.getId())
                .stream()
                .map(k -> RequirementKeywordDto.builder()
                        .id(k.getId())
                        .requirementId(req.getId())
                        .keyword(k.getKeyword())
                        .weight(k.getWeight())
                        .build())
                .toList();

        return RequirementDto.builder()
                .id(req.getId())
                .documentId(req.getDocument().getId())
                .sectionId(req.getSection() != null ? req.getSection().getId() : null)
                .requirementType(req.getRequirementType().name())
                .requirementIdentifier(req.getRequirementIdentifier())
                .title(req.getTitle())
                .description(req.getDescription())
                .priority(req.getPriority() != null ? req.getPriority().name() : null)
                .confidenceScore(req.getConfidenceScore())
                .pageNumber(req.getPageNumber())
                .lineNumber(req.getLineNumber())
                .parentRequirementId(req.getParentRequirement() != null ? req.getParentRequirement().getId() : null)
                .status(req.getStatus().name())
                .keywords(keywords)
                .createdAt(req.getCreatedAt())
                .updatedAt(req.getUpdatedAt())
                .build();
    }

    private RequirementSectionDto toSectionDto(RequirementSection section) {
        return RequirementSectionDto.builder()
                .id(section.getId())
                .documentId(section.getDocument().getId())
                .sectionNumber(section.getSectionNumber())
                .sectionTitle(section.getSectionTitle())
                .sectionLevel(section.getSectionLevel())
                .parentSectionId(section.getParentSection() != null ? section.getParentSection().getId() : null)
                .startPage(section.getStartPage())
                .endPage(section.getEndPage())
                .build();
    }

    private RequirementRelationshipDto toRelationshipDto(RequirementRelationship rel) {
        return RequirementRelationshipDto.builder()
                .id(rel.getId())
                .sourceRequirementId(rel.getSourceRequirement().getId())
                .sourceRequirementIdentifier(rel.getSourceRequirement().getRequirementIdentifier())
                .targetRequirementId(rel.getTargetRequirement().getId())
                .targetRequirementIdentifier(rel.getTargetRequirement().getRequirementIdentifier())
                .relationshipType(rel.getRelationshipType().name())
                .build();
    }

    private RequirementKeywordDto toKeywordDto(RequirementKeyword keyword) {
        return RequirementKeywordDto.builder()
                .id(keyword.getId())
                .requirementId(keyword.getRequirement().getId())
                .keyword(keyword.getKeyword())
                .weight(keyword.getWeight())
                .build();
    }

    private void verifyProjectOwnership(UUID projectId, UUID userId) {
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
        if (!project.getOwner().getId().equals(userId)) {
            throw new UnauthorizedProjectAccessException(projectId, userId);
        }
    }
}
