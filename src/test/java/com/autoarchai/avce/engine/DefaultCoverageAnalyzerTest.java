package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.RequirementCoverageDto;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ElementType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DefaultCoverageAnalyzerTest {

    private DefaultCoverageAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new DefaultCoverageAnalyzer();
    }

    @Test
    void shouldReturnEmptyForNoRequirements() {
        List<RequirementCoverageDto> result = analyzer.analyzeCoverage(
                List.of(), List.of(), List.of(), List.of(), List.of());
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldDetectCoveredRequirement() {
        UUID modelId = UUID.randomUUID();
        ArchitectureElement element = ArchitectureElement.builder()
                .id(UUID.randomUUID())
                .modelId(modelId)
                .name("Auth Service")
                .elementType(ElementType.SERVICE)
                .sourceRequirementId("REQ-001")
                .build();

        List<RequirementCoverageDto> result = analyzer.analyzeCoverage(
                List.of(element), List.of(), List.of(), List.of(), List.of("REQ-001"));

        assertEquals(1, result.size());
        assertTrue(result.get(0).isCovered());
        assertFalse(result.get(0).coveredByElements().isEmpty());
    }

    @Test
    void shouldDetectUncoveredRequirement() {
        List<RequirementCoverageDto> result = analyzer.analyzeCoverage(
                List.of(), List.of(), List.of(), List.of(), List.of("REQ-999"));

        assertEquals(1, result.size());
        assertFalse(result.get(0).isCovered());
        assertFalse(result.get(0).coverageGaps().isEmpty());
    }

    @Test
    void shouldHandleNullStrings() {
        UUID modelId = UUID.randomUUID();
        ArchitectureElement element = ArchitectureElement.builder()
                .id(UUID.randomUUID())
                .modelId(modelId)
                .name("Service")
                .elementType(ElementType.SERVICE)
                .sourceRequirementId(null)
                .build();

        List<RequirementCoverageDto> result = analyzer.analyzeCoverage(
                List.of(element), List.of(), List.of(), List.of(), List.of("REQ-001"));

        assertEquals(1, result.size());
        assertFalse(result.get(0).isCovered());
    }
}
