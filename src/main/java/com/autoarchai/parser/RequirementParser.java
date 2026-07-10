package com.autoarchai.parser;

import com.autoarchai.dto.ParseResultDto;
import com.autoarchai.dto.RequirementDto;
import com.autoarchai.dto.RequirementKeywordDto;
import com.autoarchai.dto.RequirementRelationshipDto;
import com.autoarchai.dto.RequirementSectionDto;
import com.autoarchai.entity.RequirementType;
import com.autoarchai.parser.RequirementDetectionEngine.RawRequirement;
import com.autoarchai.parser.RelationshipBuilder.RawRelationship;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class RequirementParser {

    private final TextExtractor textExtractor;
    private final SectionDetectionEngine sectionDetectionEngine;
    private final RequirementDetectionEngine requirementDetectionEngine;
    private final RequirementClassifier classifier;
    private final RequirementIdentifierGenerator identifierGenerator;
    private final RelationshipBuilder relationshipBuilder;
    private final KeywordExtractor keywordExtractor;
    private final ConfidenceScorer confidenceScorer;

    public RequirementParser(TextExtractor textExtractor,
                             SectionDetectionEngine sectionDetectionEngine,
                             RequirementDetectionEngine requirementDetectionEngine,
                             RequirementClassifier classifier,
                             RequirementIdentifierGenerator identifierGenerator,
                             RelationshipBuilder relationshipBuilder,
                             KeywordExtractor keywordExtractor,
                             ConfidenceScorer confidenceScorer) {
        this.textExtractor = textExtractor;
        this.sectionDetectionEngine = sectionDetectionEngine;
        this.requirementDetectionEngine = requirementDetectionEngine;
        this.classifier = classifier;
        this.identifierGenerator = identifierGenerator;
        this.relationshipBuilder = relationshipBuilder;
        this.keywordExtractor = keywordExtractor;
        this.confidenceScorer = confidenceScorer;
    }

    public ParseResultDto parse(byte[] content, String fileExtension) {
        long startTime = System.currentTimeMillis();
        String text = extractText(content, fileExtension);

        List<RequirementSectionDto> sectionDtos = sectionDetectionEngine.detectSections(text);

        List<RawRequirement> rawRequirements = requirementDetectionEngine.detectRequirements(text, sectionDtos);

        List<ParserRequirement> parserReqs = new ArrayList<>();
        for (RawRequirement raw : rawRequirements) {
            String sectionTitle = findSectionTitle(sectionDtos, raw.sectionId());
            RequirementType type = classifier.classify(raw.fullText(), sectionTitle);
            List<String> matchedKeywords = raw.keywordMatches().keySet().stream().toList();
            double confidence = confidenceScorer.calculate(
                    raw.fullText(), sectionTitle, raw.pageNumber(),
                    matchedKeywords, false
            );
            parserReqs.add(new ParserRequirement(
                    raw.id(), raw.sectionId(), null,
                    raw.title(), raw.fullText(), raw.pageNumber(),
                    raw.lineNumber(), type, confidence, raw.keywordMatches()
            ));
        }

        identifierGenerator.generateIdentifiers(parserReqs);

        List<RawRelationship> rawRelationships = relationshipBuilder.buildRelationships(parserReqs);

        Map<UUID, List<KeywordExtractor.KeywordEntry>> keywordMap = extractKeywordsForRequirements(parserReqs);

        long processingTime = System.currentTimeMillis() - startTime;

        List<RequirementDto> requirementDtos = parserReqs.stream()
                .map(req -> mapToRequirementDto(req, keywordMap.getOrDefault(req.id(), List.of())))
                .toList();

        List<RequirementRelationshipDto> relationshipDtos = rawRelationships.stream()
                .map(this::mapToRelationshipDto)
                .toList();

        int keywordCount = keywordMap.values().stream().mapToInt(List::size).sum();

        return ParseResultDto.builder()
                .sectionCount(sectionDtos.size())
                .requirementCount(requirementDtos.size())
                .relationshipCount(relationshipDtos.size())
                .keywordCount(keywordCount)
                .processingTimeMs(processingTime)
                .sections(sectionDtos)
                .requirements(requirementDtos)
                .relationships(relationshipDtos)
                .build();
    }

    private String extractText(byte[] content, String fileExtension) {
        try {
            return textExtractor.extractText(content, fileExtension);
        } catch (Exception e) {
            return new String(content, java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    private String findSectionTitle(List<RequirementSectionDto> sections, UUID sectionId) {
        if (sectionId == null) return null;
        return sections.stream()
                .filter(s -> s.id().equals(sectionId))
                .findFirst()
                .map(RequirementSectionDto::sectionTitle)
                .orElse(null);
    }

    private Map<UUID, List<KeywordExtractor.KeywordEntry>> extractKeywordsForRequirements(
            List<ParserRequirement> requirements) {
        return requirements.stream()
                .collect(Collectors.toMap(
                        ParserRequirement::id,
                        req -> keywordExtractor.extractKeywords(req.fullText())
                ));
    }

    private RequirementDto mapToRequirementDto(
            ParserRequirement req, List<KeywordExtractor.KeywordEntry> keywords) {
        List<RequirementKeywordDto> keywordDtos = keywords.stream()
                .map(k -> RequirementKeywordDto.builder()
                        .requirementId(req.id())
                        .keyword(k.keyword())
                        .weight(k.weight())
                        .build())
                .toList();

        return RequirementDto.builder()
                .id(req.id())
                .sectionId(req.sectionId())
                .requirementType(req.requirementType().name())
                .requirementIdentifier(req.requirementIdentifier())
                .title(req.title())
                .description(req.fullText())
                .confidenceScore(req.confidenceScore())
                .pageNumber(req.pageNumber())
                .lineNumber(req.lineNumber())
                .status("PARSED")
                .keywords(keywordDtos)
                .build();
    }

    private RequirementRelationshipDto mapToRelationshipDto(RawRelationship rel) {
        return RequirementRelationshipDto.builder()
                .id(rel.id())
                .sourceRequirementId(rel.sourceId())
                .targetRequirementId(rel.targetId())
                .relationshipType(rel.type().name())
                .build();
    }
}
