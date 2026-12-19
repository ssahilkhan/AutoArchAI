package com.autoarchai.aqie.engine;

import com.autoarchai.aqie.config.QualityEngineProperties;
import com.autoarchai.aqie.dto.QualityDimensionScoreDto;
import com.autoarchai.aqie.entity.QualityDimension;
import com.autoarchai.avce.dto.*;
import com.autoarchai.avce.entity.*;
import com.autoarchai.model.dto.ArchitectureElementDto;
import com.autoarchai.model.dto.ArchitectureModelDto;
import com.autoarchai.model.dto.ArchitectureRelationshipDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultScoringEngineTest {

    @Mock
    private QualityEngineProperties properties;

    @InjectMocks
    private DefaultScoringEngine scoringEngine;

    private UUID projectId;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        lenient().when(properties.getDimensionWeights()).thenReturn(new HashMap<>());
        lenient().when(properties.getDebtEstimation()).thenReturn(new QualityEngineProperties.DebtEstimation());
    }

    @Test
    void score_withNullValidationReport_returns14Dimensions() {
        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, null, null);

        assertThat(scores).hasSize(14);
        Set<QualityDimension> dimensions = new HashSet<>();
        for (QualityDimensionScoreDto score : scores) {
            dimensions.add(score.dimension());
        }
        assertThat(dimensions).containsExactlyInAnyOrder(QualityDimension.values());
    }

    @Test
    void score_withNullValidationReport_allScoresClamped() {
        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, null, null);

        for (QualityDimensionScoreDto score : scores) {
            assertThat(score.rawScore()).isBetween(0.0, 100.0);
            assertThat(score.weight()).isEqualTo(1.0);
        }
    }

    @Test
    void score_withNullValidationReport_lowConfidence() {
        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, null, null);

        for (QualityDimensionScoreDto score : scores) {
            assertThat(score.confidence()).isLessThan(0.9);
        }
    }

    @Test
    void score_withEmptyValidationReport_returns14Dimensions() {
        ValidationReportDto report = ValidationReportDto.builder()
                .findings(List.of())
                .smells(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .totalFindings(0)
                .criticalCount(0)
                .highCount(0)
                .mediumCount(0)
                .lowCount(0)
                .infoCount(0)
                .isValid(true)
                .overallComplianceScore(50.0)
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, report, null);

        assertThat(scores).hasSize(14);
    }

    @Test
    void score_withFullValidationReport_appliesFindingsAndSmells() {
        ArchitectureSmellDto smell = ArchitectureSmellDto.builder()
                .smellType(SmellType.GOD_COMPONENT)
                .componentName("TestComponent")
                .description("God component detected")
                .severity(FindingSeverity.HIGH)
                .build();

        RiskAssessmentDto risk = RiskAssessmentDto.builder()
                .riskCategory(RiskCategory.SECURITY)
                .riskScore(7.5)
                .impact(6.0)
                .description("Security risk")
                .build();

        ValidationFindingDto finding = ValidationFindingDto.builder()
                .findingId("F001")
                .category(ValidationCategory.SECURITY)
                .severity(FindingSeverity.HIGH)
                .description("Security issue")
                .build();

        ComplianceScoreDto compliance = ComplianceScoreDto.builder()
                .principle(CompliancePrinciple.SOLID)
                .score(75.0)
                .maxScore(100.0)
                .passedRules(8)
                .failedRules(2)
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .findings(List.of(finding))
                .smells(List.of(smell))
                .risks(List.of(risk))
                .complianceScores(List.of(compliance))
                .technologyChecks(List.of())
                .coverage(List.of())
                .totalFindings(1)
                .criticalCount(0)
                .highCount(1)
                .mediumCount(0)
                .isValid(true)
                .overallComplianceScore(70.0)
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, report, null);

        assertThat(scores).hasSize(14);
        for (QualityDimensionScoreDto score : scores) {
            assertThat(score.rawScore()).isBetween(0.0, 100.0);
        }
    }

    @Test
    void score_withArchitectureModel_includesArchitectureReferences() {
        ArchitectureElementDto element = ArchitectureElementDto.builder()
                .id(UUID.randomUUID())
                .elementType("SERVICE")
                .name("UserService")
                .build();

        ArchitectureRelationshipDto relationship = ArchitectureRelationshipDto.builder()
                .id(UUID.randomUUID())
                .sourceElementId(UUID.randomUUID())
                .targetElementId(UUID.randomUUID())
                .relationshipType("DEPENDS_ON")
                .build();

        ArchitectureModelDto model = ArchitectureModelDto.builder()
                .id(UUID.randomUUID())
                .modelName("Test Model")
                .elementCount(5)
                .relationshipCount(3)
                .elements(List.of(element))
                .relationships(List.of(relationship))
                .isValid(true)
                .validationErrorCount(0)
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, null, model);

        assertThat(scores).hasSize(14);
        boolean hasArchRef = scores.stream()
                .anyMatch(s -> s.architectureReferences() != null && !s.architectureReferences().isEmpty());
        assertThat(hasArchRef).isTrue();
    }

    @Test
    void score_allDimensionsAreScored() {
        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, null, null);

        Set<QualityDimension> scoredDimensions = new HashSet<>();
        for (QualityDimensionScoreDto score : scores) {
            scoredDimensions.add(score.dimension());
        }

        assertThat(scoredDimensions).containsExactlyInAnyOrder(
                QualityDimension.MAINTAINABILITY,
                QualityDimension.SCALABILITY,
                QualityDimension.RELIABILITY,
                QualityDimension.SECURITY,
                QualityDimension.PERFORMANCE_READINESS,
                QualityDimension.AVAILABILITY,
                QualityDimension.MODULARITY,
                QualityDimension.COUPLING,
                QualityDimension.COHESION,
                QualityDimension.COMPLEXITY,
                QualityDimension.TECHNICAL_DEBT,
                QualityDimension.DEPLOYMENT_READINESS,
                QualityDimension.EXTENSIBILITY,
                QualityDimension.TESTABILITY
        );
    }

    @Test
    void score_scoresAreClampedToZeroToOneHundred() {
        ValidationReportDto report = ValidationReportDto.builder()
                .findings(List.of())
                .smells(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .totalFindings(100)
                .criticalCount(50)
                .highCount(50)
                .mediumCount(50)
                .isValid(false)
                .overallComplianceScore(0.0)
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, report, null);

        for (QualityDimensionScoreDto score : scores) {
            assertThat(score.rawScore()).isBetween(0.0, 100.0);
            assertThat(score.weightedScore()).isBetween(0.0, 100.0);
        }
    }

    @Test
    void score_withCustomDimensionWeights_appliesWeights() {
        Map<String, Double> weights = new HashMap<>();
        weights.put("SECURITY", 2.0);
        weights.put("MAINTAINABILITY", 1.5);
        when(properties.getDimensionWeights()).thenReturn(weights);

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, null, null);

        QualityDimensionScoreDto securityScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.SECURITY)
                .findFirst().orElseThrow();
        assertThat(securityScore.weight()).isEqualTo(2.0);
        assertThat(securityScore.weightedScore()).isEqualTo(securityScore.rawScore() * 2.0);

        QualityDimensionScoreDto maintainabilityScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.MAINTAINABILITY)
                .findFirst().orElseThrow();
        assertThat(maintainabilityScore.weight()).isEqualTo(1.5);
    }

    @Test
    void score_withArchitectureModelAndValidationReport_highestConfidence() {
        ArchitectureModelDto model = ArchitectureModelDto.builder()
                .modelName("Test")
                .elementCount(1)
                .relationshipCount(1)
                .elements(List.of())
                .relationships(List.of())
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .findings(List.of())
                .smells(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .totalFindings(0)
                .isValid(true)
                .overallComplianceScore(80.0)
                .build();

        List<QualityDimensionScoreDto> scoresWithBoth = scoringEngine.score(projectId, report, model);
        List<QualityDimensionScoreDto> scoresWithNeither = scoringEngine.score(projectId, null, null);

        for (QualityDimensionScoreDto scoreWith : scoresWithBoth) {
            QualityDimensionScoreDto scoreWithout = scoresWithNeither.stream()
                    .filter(s -> s.dimension() == scoreWith.dimension())
                    .findFirst().orElseThrow();
            assertThat(scoreWith.confidence()).isGreaterThanOrEqualTo(scoreWithout.confidence());
        }
    }

    @Test
    void score_withHighCriticalFindings_reducesScores() {
        ValidationReportDto report = ValidationReportDto.builder()
                .findings(List.of())
                .smells(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .totalFindings(0)
                .criticalCount(10)
                .highCount(10)
                .mediumCount(0)
                .isValid(false)
                .overallComplianceScore(50.0)
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, report, null);

        QualityDimensionScoreDto maintainabilityScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.MAINTAINABILITY)
                .findFirst().orElseThrow();
        assertThat(maintainabilityScore.rawScore()).isLessThan(50.0);
    }

    @Test
    void score_weightedScoreEqualsRawScoreTimesWeight() {
        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, null, null);

        for (QualityDimensionScoreDto score : scores) {
            assertThat(score.weightedScore()).isEqualTo(score.rawScore() * score.weight());
        }
    }

    @Test
    void score_modularityWithLowRatio_boostsScore() {
        ArchitectureModelDto model = ArchitectureModelDto.builder()
                .modelName("Test")
                .elementCount(10)
                .relationshipCount(5)
                .elements(List.of(
                        ArchitectureElementDto.builder().id(UUID.randomUUID()).elementType("MODULE").build(),
                        ArchitectureElementDto.builder().id(UUID.randomUUID()).elementType("SERVICE").build()
                ))
                .relationships(List.of())
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, null, model);

        QualityDimensionScoreDto modularityScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.MODULARITY)
                .findFirst().orElseThrow();
        assertThat(modularityScore.rawScore()).isGreaterThan(50.0);
    }

    @Test
    void score_couplingWithArchitectureModel_calculatesAvgDependencies() {
        UUID e1 = UUID.randomUUID();
        UUID e2 = UUID.randomUUID();

        ArchitectureModelDto model = ArchitectureModelDto.builder()
                .modelName("Test")
                .elementCount(2)
                .relationshipCount(8)
                .elements(List.of(
                        ArchitectureElementDto.builder().id(e1).elementType("SERVICE").build(),
                        ArchitectureElementDto.builder().id(e2).elementType("SERVICE").build()
                ))
                .relationships(List.of(
                        ArchitectureRelationshipDto.builder().id(UUID.randomUUID()).sourceElementId(e1).targetElementId(e2).relationshipType("DEPENDS_ON").build(),
                        ArchitectureRelationshipDto.builder().id(UUID.randomUUID()).sourceElementId(e1).targetElementId(e2).relationshipType("DEPENDS_ON").build(),
                        ArchitectureRelationshipDto.builder().id(UUID.randomUUID()).sourceElementId(e1).targetElementId(e2).relationshipType("DEPENDS_ON").build(),
                        ArchitectureRelationshipDto.builder().id(UUID.randomUUID()).sourceElementId(e1).targetElementId(e2).relationshipType("DEPENDS_ON").build(),
                        ArchitectureRelationshipDto.builder().id(UUID.randomUUID()).sourceElementId(e2).targetElementId(e1).relationshipType("DEPENDS_ON").build(),
                        ArchitectureRelationshipDto.builder().id(UUID.randomUUID()).sourceElementId(e2).targetElementId(e1).relationshipType("DEPENDS_ON").build(),
                        ArchitectureRelationshipDto.builder().id(UUID.randomUUID()).sourceElementId(e2).targetElementId(e1).relationshipType("DEPENDS_ON").build(),
                        ArchitectureRelationshipDto.builder().id(UUID.randomUUID()).sourceElementId(e2).targetElementId(e1).relationshipType("DEPENDS_ON").build()
                ))
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, null, model);

        QualityDimensionScoreDto couplingScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.COUPLING)
                .findFirst().orElseThrow();
        assertThat(couplingScore.rawScore()).isLessThan(60.0);
    }

    @Test
    void score_extensibilityWithInterfacesAndBoundedContexts_boostsScore() {
        ArchitectureModelDto model = ArchitectureModelDto.builder()
                .modelName("Test")
                .elementCount(5)
                .relationshipCount(2)
                .elements(List.of(
                        ArchitectureElementDto.builder().id(UUID.randomUUID()).elementType("INTERFACE").build(),
                        ArchitectureElementDto.builder().id(UUID.randomUUID()).elementType("INTERFACE").build(),
                        ArchitectureElementDto.builder().id(UUID.randomUUID()).elementType("BOUNDED_CONTEXT").build(),
                        ArchitectureElementDto.builder().id(UUID.randomUUID()).elementType("AGGREGATE").build(),
                        ArchitectureElementDto.builder().id(UUID.randomUUID()).elementType("SERVICE").build()
                ))
                .relationships(List.of())
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, null, model);

        QualityDimensionScoreDto extensibilityScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.EXTENSIBILITY)
                .findFirst().orElseThrow();
        assertThat(extensibilityScore.rawScore()).isGreaterThan(50.0);
        assertThat(extensibilityScore.evidence()).contains("Interfaces:");
        assertThat(extensibilityScore.evidence()).contains("Bounded contexts:");
    }

    @Test
    void score_securityWithSecurityBoundaryElements_boostsScore() {
        ArchitectureModelDto model = ArchitectureModelDto.builder()
                .modelName("Test")
                .elementCount(2)
                .relationshipCount(1)
                .elements(List.of(
                        ArchitectureElementDto.builder().id(UUID.randomUUID()).elementType("SECURITY_BOUNDARY").build(),
                        ArchitectureElementDto.builder().id(UUID.randomUUID()).elementType("SERVICE").build()
                ))
                .relationships(List.of())
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, null, model);

        QualityDimensionScoreDto securityScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.SECURITY)
                .findFirst().orElseThrow();
        assertThat(securityScore.evidence()).contains("Security boundaries defined");
    }

    @Test
    void score_reliabilityWithValidArchitecture_boostsScore() {
        ValidationReportDto report = ValidationReportDto.builder()
                .findings(List.of())
                .smells(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .totalFindings(0)
                .criticalCount(0)
                .isValid(true)
                .overallComplianceScore(80.0)
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, report, null);

        QualityDimensionScoreDto reliabilityScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.RELIABILITY)
                .findFirst().orElseThrow();
        assertThat(reliabilityScore.rawScore()).isGreaterThan(60.0);
    }

    @Test
    void score_deploymentReadinessWithTechnologyIssues_reducesScore() {
        TechnologyCompatibilityDto tech = TechnologyCompatibilityDto.builder()
                .technologyA("Legacy DB")
                .technologyB("New Framework")
                .isCompatible(false)
                .description("Incompatible")
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .findings(List.of())
                .smells(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of(tech))
                .coverage(List.of())
                .totalFindings(0)
                .isValid(false)
                .overallComplianceScore(50.0)
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, report, null);

        QualityDimensionScoreDto deploymentScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.DEPLOYMENT_READINESS)
                .findFirst().orElseThrow();
        assertThat(deploymentScore.rawScore()).isLessThan(50.0);
    }

    @Test
    void score_technicalDebtDimension_withCriticalFindings_reducesScore() {
        ValidationReportDto report = ValidationReportDto.builder()
                .findings(List.of())
                .smells(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .totalFindings(0)
                .criticalCount(5)
                .highCount(3)
                .mediumCount(2)
                .isValid(true)
                .overallComplianceScore(70.0)
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, report, null);

        QualityDimensionScoreDto tdScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.TECHNICAL_DEBT)
                .findFirst().orElseThrow();
        assertThat(tdScore.rawScore()).isLessThan(65.0);
    }

    @Test
    void score_testabilityWithCircularDependencies_reducesScore() {
        ValidationReportDto report = ValidationReportDto.builder()
                .findings(List.of())
                .smells(List.of(
                        ArchitectureSmellDto.builder()
                                .smellType(SmellType.CIRCULAR_DEPENDENCY)
                                .severity(FindingSeverity.HIGH)
                                .build(),
                        ArchitectureSmellDto.builder()
                                .smellType(SmellType.GOD_COMPONENT)
                                .severity(FindingSeverity.HIGH)
                                .build()
                ))
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .totalFindings(5)
                .criticalCount(0)
                .highCount(0)
                .isValid(true)
                .overallComplianceScore(50.0)
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, report, null);

        QualityDimensionScoreDto testabilityScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.TESTABILITY)
                .findFirst().orElseThrow();
        assertThat(testabilityScore.rawScore()).isLessThan(45.0);
    }

    @Test
    void score_withModelValidationErrors_reducesMaintainability() {
        ArchitectureModelDto model = ArchitectureModelDto.builder()
                .modelName("Test")
                .elementCount(10)
                .relationshipCount(5)
                .elements(List.of())
                .relationships(List.of())
                .validationErrorCount(5)
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, null, model);

        QualityDimensionScoreDto maintainabilityScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.MAINTAINABILITY)
                .findFirst().orElseThrow();
        assertThat(maintainabilityScore.rawScore()).isLessThan(50.0);
    }

    @Test
    void score_availabilityWithEventDrivenComponents_boostsScore() {
        ArchitectureModelDto model = ArchitectureModelDto.builder()
                .modelName("Test")
                .elementCount(3)
                .relationshipCount(1)
                .elements(List.of(
                        ArchitectureElementDto.builder().id(UUID.randomUUID()).elementType("EVENT").build(),
                        ArchitectureElementDto.builder().id(UUID.randomUUID()).elementType("EVENT").build(),
                        ArchitectureElementDto.builder().id(UUID.randomUUID()).elementType("SERVICE").build()
                ))
                .relationships(List.of())
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, null, model);

        QualityDimensionScoreDto availabilityScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.AVAILABILITY)
                .findFirst().orElseThrow();
        assertThat(availabilityScore.rawScore()).isGreaterThan(55.0);
    }

    @Test
    void score_cohesionWithLowCohesionSmells_reducesScore() {
        ValidationReportDto report = ValidationReportDto.builder()
                .findings(List.of())
                .smells(List.of(
                        ArchitectureSmellDto.builder()
                                .smellType(SmellType.LOW_COHESION)
                                .severity(FindingSeverity.HIGH)
                                .build(),
                        ArchitectureSmellDto.builder()
                                .smellType(SmellType.DUPLICATE_RESPONSIBILITY)
                                .severity(FindingSeverity.MEDIUM)
                                .build()
                ))
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .totalFindings(0)
                .criticalCount(0)
                .isValid(true)
                .overallComplianceScore(50.0)
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, report, null);

        QualityDimensionScoreDto cohesionScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.COHESION)
                .findFirst().orElseThrow();
        assertThat(cohesionScore.rawScore()).isLessThan(55.0);
    }

    @Test
    void score_complexityWithHighFindings_reducesScore() {
        ValidationReportDto report = ValidationReportDto.builder()
                .findings(List.of())
                .smells(List.of(
                        ArchitectureSmellDto.builder()
                                .smellType(SmellType.EXCESSIVE_DEPENDENCIES)
                                .severity(FindingSeverity.HIGH)
                                .build(),
                        ArchitectureSmellDto.builder()
                                .smellType(SmellType.LAYER_VIOLATION)
                                .severity(FindingSeverity.MEDIUM)
                                .build()
                ))
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .totalFindings(20)
                .criticalCount(0)
                .isValid(true)
                .overallComplianceScore(50.0)
                .build();

        List<QualityDimensionScoreDto> scores = scoringEngine.score(projectId, report, null);

        QualityDimensionScoreDto complexityScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.COMPLEXITY)
                .findFirst().orElseThrow();
        assertThat(complexityScore.rawScore()).isLessThan(60.0);
    }
}
