package com.autoarchai.aqie.engine;

import com.autoarchai.aqie.config.QualityEngineProperties;
import com.autoarchai.aqie.dto.TechnicalDebtItemDto;
import com.autoarchai.aqie.entity.DebtCategory;
import com.autoarchai.aqie.entity.DebtSeverity;
import com.autoarchai.avce.dto.*;
import com.autoarchai.avce.entity.*;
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
class DefaultTechnicalDebtEngineTest {

    @Mock
    private QualityEngineProperties properties;

    @InjectMocks
    private DefaultTechnicalDebtEngine debtEngine;

    private UUID projectId;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        QualityEngineProperties.DebtEstimation estimation = new QualityEngineProperties.DebtEstimation();
        lenient().when(properties.getDebtEstimation()).thenReturn(estimation);
    }

    @Test
    void estimateDebt_withNullReport_returnsEmptyList() {
        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, null);

        assertThat(items).isEmpty();
    }

    @Test
    void estimateDebt_architectureDebtFromSmells() {
        ArchitectureSmellDto smell = ArchitectureSmellDto.builder()
                .smellType(SmellType.GOD_COMPONENT)
                .componentName("OrderService")
                .description("OrderService is too large")
                .severity(FindingSeverity.CRITICAL)
                .evidence("1000+ lines")
                .recommendedFix("Decompose into smaller services")
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of(smell))
                .findings(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        assertThat(items).isNotEmpty();
        List<TechnicalDebtItemDto> archItems = items.stream()
                .filter(i -> i.debtCategory() == DebtCategory.ARCHITECTURE)
                .toList();
        assertThat(archItems).isNotEmpty();
        assertThat(archItems.get(0).title()).contains("God component");
        assertThat(archItems.get(0).severity()).isEqualTo(DebtSeverity.CRITICAL);
        assertThat(archItems.get(0).affectedComponents()).contains("OrderService");
    }

    @Test
    void estimateDebt_codeDebtFromGodComponent() {
        ArchitectureSmellDto smell = ArchitectureSmellDto.builder()
                .smellType(SmellType.GOD_COMPONENT)
                .componentName("MainController")
                .description("God component")
                .severity(FindingSeverity.HIGH)
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of(smell))
                .findings(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        List<TechnicalDebtItemDto> codeItems = items.stream()
                .filter(i -> i.debtCategory() == DebtCategory.CODE)
                .toList();
        assertThat(codeItems).isNotEmpty();
        assertThat(codeItems.get(0).title()).contains("Code quality issue");
    }

    @Test
    void estimateDebt_codeDebtFromLowCohesion() {
        ArchitectureSmellDto smell = ArchitectureSmellDto.builder()
                .smellType(SmellType.LOW_COHESION)
                .componentName("UserService")
                .description("Low cohesion")
                .severity(FindingSeverity.MEDIUM)
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of(smell))
                .findings(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        List<TechnicalDebtItemDto> codeItems = items.stream()
                .filter(i -> i.debtCategory() == DebtCategory.CODE)
                .toList();
        assertThat(codeItems).isNotEmpty();
        assertThat(codeItems.get(0).severity()).isEqualTo(DebtSeverity.MEDIUM);
    }

    @Test
    void estimateDebt_codeDebtFromDuplicateResponsibility() {
        ArchitectureSmellDto smell = ArchitectureSmellDto.builder()
                .smellType(SmellType.DUPLICATE_RESPONSIBILITY)
                .componentName("AuthModule")
                .description("Duplicate responsibility")
                .severity(FindingSeverity.HIGH)
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of(smell))
                .findings(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        List<TechnicalDebtItemDto> codeItems = items.stream()
                .filter(i -> i.debtCategory() == DebtCategory.CODE)
                .toList();
        assertThat(codeItems).isNotEmpty();
    }

    @Test
    void estimateDebt_technologyDebtFromIncompatibleTechnologies() {
        TechnologyCompatibilityDto tech = TechnologyCompatibilityDto.builder()
                .technologyA("Java 8")
                .technologyB("Spring Boot 3")
                .isCompatible(false)
                .description("Java 8 is not compatible with Spring Boot 3")
                .recommendation("Upgrade to Java 17")
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of())
                .findings(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of(tech))
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        List<TechnicalDebtItemDto> techItems = items.stream()
                .filter(i -> i.debtCategory() == DebtCategory.TECHNOLOGY)
                .toList();
        assertThat(techItems).isNotEmpty();
        assertThat(techItems.get(0).title()).contains("Technology incompatibility");
        assertThat(techItems.get(0).severity()).isEqualTo(DebtSeverity.HIGH);
        assertThat(techItems.get(0).affectedComponents()).contains("Java 8");
        assertThat(techItems.get(0).affectedComponents()).contains("Spring Boot 3");
    }

    @Test
    void estimateDebt_securityDebtFromFindings() {
        ValidationFindingDto finding = ValidationFindingDto.builder()
                .findingId("SEC-001")
                .category(ValidationCategory.SECURITY)
                .severity(FindingSeverity.CRITICAL)
                .description("SQL injection vulnerability")
                .affectedComponents(List.of("UserController"))
                .evidence("Unparameterized query")
                .recommendedFix("Use parameterized queries")
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of())
                .findings(List.of(finding))
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        List<TechnicalDebtItemDto> secItems = items.stream()
                .filter(i -> i.debtCategory() == DebtCategory.SECURITY)
                .toList();
        assertThat(secItems).isNotEmpty();
        assertThat(secItems.get(0).title()).contains("Security finding");
        assertThat(secItems.get(0).severity()).isEqualTo(DebtSeverity.CRITICAL);
        assertThat(secItems.get(0).impact()).isEqualTo(9.0);
    }

    @Test
    void estimateDebt_securityDebtFromRisks() {
        RiskAssessmentDto risk = RiskAssessmentDto.builder()
                .riskCategory(RiskCategory.SECURITY)
                .riskScore(8.5)
                .impact(8.0)
                .description("Security risk in auth module")
                .mitigation("Implement OAuth2")
                .affectedComponents("AuthService,TokenService")
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of())
                .findings(List.of())
                .risks(List.of(risk))
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        List<TechnicalDebtItemDto> secItems = items.stream()
                .filter(i -> i.debtCategory() == DebtCategory.SECURITY)
                .toList();
        assertThat(secItems).isNotEmpty();
        assertThat(secItems.get(0).severity()).isEqualTo(DebtSeverity.CRITICAL);
        assertThat(secItems.get(0).affectedComponents()).contains("AuthService");
    }

    @Test
    void estimateDebt_performanceDebtFromRisks() {
        RiskAssessmentDto risk = RiskAssessmentDto.builder()
                .riskCategory(RiskCategory.PERFORMANCE)
                .riskScore(7.0)
                .impact(6.0)
                .description("N+1 query problem")
                .mitigation("Use batch queries")
                .affectedComponents("OrderRepository")
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of())
                .findings(List.of())
                .risks(List.of(risk))
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        List<TechnicalDebtItemDto> perfItems = items.stream()
                .filter(i -> i.debtCategory() == DebtCategory.PERFORMANCE)
                .toList();
        assertThat(perfItems).isNotEmpty();
        assertThat(perfItems.get(0).title()).contains("Performance risk");
        assertThat(perfItems.get(0).severity()).isEqualTo(DebtSeverity.HIGH);
    }

    @Test
    void estimateDebt_maintainabilityDebtFromLowCompliance() {
        ComplianceScoreDto compliance = ComplianceScoreDto.builder()
                .principle(CompliancePrinciple.SOLID)
                .score(45.0)
                .maxScore(100.0)
                .passedRules(5)
                .failedRules(5)
                .details("Several SOLID violations found")
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of())
                .findings(List.of())
                .risks(List.of())
                .complianceScores(List.of(compliance))
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        List<TechnicalDebtItemDto> maintItems = items.stream()
                .filter(i -> i.debtCategory() == DebtCategory.MAINTAINABILITY)
                .toList();
        assertThat(maintItems).isNotEmpty();
        assertThat(maintItems.get(0).title()).contains("Low compliance");
        assertThat(maintItems.get(0).severity()).isEqualTo(DebtSeverity.MEDIUM);
    }

    @Test
    void estimateDebt_maintainabilityDebtVeryLowCompliance_isHighSeverity() {
        ComplianceScoreDto compliance = ComplianceScoreDto.builder()
                .principle(CompliancePrinciple.CLEAN_ARCHITECTURE)
                .score(20.0)
                .maxScore(100.0)
                .passedRules(2)
                .failedRules(8)
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of())
                .findings(List.of())
                .risks(List.of())
                .complianceScores(List.of(compliance))
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        List<TechnicalDebtItemDto> maintItems = items.stream()
                .filter(i -> i.debtCategory() == DebtCategory.MAINTAINABILITY)
                .toList();
        assertThat(maintItems).isNotEmpty();
        assertThat(maintItems.get(0).severity()).isEqualTo(DebtSeverity.HIGH);
    }

    @Test
    void estimateDebt_severityMapping_criticalMapsToCritical() {
        ArchitectureSmellDto smell = ArchitectureSmellDto.builder()
                .smellType(SmellType.CIRCULAR_DEPENDENCY)
                .severity(FindingSeverity.CRITICAL)
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of(smell))
                .findings(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        assertThat(items).isNotEmpty();
        assertThat(items.get(0).severity()).isEqualTo(DebtSeverity.CRITICAL);
        assertThat(items.get(0).priority()).isEqualTo(com.autoarchai.aqie.entity.RecommendationPriority.CRITICAL);
    }

    @Test
    void estimateDebt_severityMapping_lowMapsToLow() {
        ArchitectureSmellDto smell = ArchitectureSmellDto.builder()
                .smellType(SmellType.ORPHAN_COMPONENT)
                .severity(FindingSeverity.LOW)
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of(smell))
                .findings(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        assertThat(items).isNotEmpty();
        assertThat(items.get(0).severity()).isEqualTo(DebtSeverity.LOW);
        assertThat(items.get(0).impact()).isEqualTo(2.0);
    }

    @Test
    void estimateDebt_effortEstimation_criticalSeverity() {
        ArchitectureSmellDto smell = ArchitectureSmellDto.builder()
                .smellType(SmellType.GOD_COMPONENT)
                .severity(FindingSeverity.CRITICAL)
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of(smell))
                .findings(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        assertThat(items).isNotEmpty();
        assertThat(items.get(0).estimatedEffortHours()).isEqualTo(40.0);
    }

    @Test
    void estimateDebt_effortEstimation_mediumSeverity() {
        ArchitectureSmellDto smell = ArchitectureSmellDto.builder()
                .smellType(SmellType.ORPHAN_COMPONENT)
                .severity(FindingSeverity.MEDIUM)
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of(smell))
                .findings(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        assertThat(items).isNotEmpty();
        assertThat(items.get(0).estimatedEffortHours()).isEqualTo(8.0);
    }

    @Test
    void estimateDebt_riskScoreToSeverity_highScoreIsCritical() {
        RiskAssessmentDto risk = RiskAssessmentDto.builder()
                .riskCategory(RiskCategory.MAINTAINABILITY)
                .riskScore(9.0)
                .impact(8.0)
                .description("High risk")
                .mitigation("Refactor")
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of())
                .findings(List.of())
                .risks(List.of(risk))
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        List<TechnicalDebtItemDto> archItems = items.stream()
                .filter(i -> i.debtCategory() == DebtCategory.ARCHITECTURE)
                .toList();
        assertThat(archItems).isNotEmpty();
        assertThat(archItems.get(0).severity()).isEqualTo(DebtSeverity.CRITICAL);
    }

    @Test
    void estimateDebt_riskScoreToSeverity_mediumScoreIsMedium() {
        RiskAssessmentDto risk = RiskAssessmentDto.builder()
                .riskCategory(RiskCategory.RELIABILITY)
                .riskScore(4.5)
                .impact(4.0)
                .description("Medium risk")
                .mitigation("Monitor")
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of())
                .findings(List.of())
                .risks(List.of(risk))
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        List<TechnicalDebtItemDto> archItems = items.stream()
                .filter(i -> i.debtCategory() == DebtCategory.ARCHITECTURE)
                .toList();
        assertThat(archItems).isNotEmpty();
        assertThat(archItems.get(0).severity()).isEqualTo(DebtSeverity.MEDIUM);
    }

    @Test
    void estimateDebt_performanceFindingCreatesDebtItem() {
        ValidationFindingDto finding = ValidationFindingDto.builder()
                .findingId("PERF-001")
                .category(ValidationCategory.PERFORMANCE)
                .severity(FindingSeverity.HIGH)
                .description("Missing database index")
                .affectedComponents(List.of("OrderRepository"))
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of())
                .findings(List.of(finding))
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        List<TechnicalDebtItemDto> perfItems = items.stream()
                .filter(i -> i.debtCategory() == DebtCategory.PERFORMANCE)
                .toList();
        assertThat(perfItems).isNotEmpty();
        assertThat(perfItems.get(0).title()).contains("Performance finding");
    }

    @Test
    void estimateDebt_emptySmellList_returnsNoArchitectureOrCodeDebt() {
        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of())
                .findings(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        assertThat(items).isEmpty();
    }

    @Test
    void estimateDebt_multipleCategories_combinesAllDebt() {
        ArchitectureSmellDto smell = ArchitectureSmellDto.builder()
                .smellType(SmellType.GOD_COMPONENT)
                .severity(FindingSeverity.HIGH)
                .componentName("Service")
                .build();

        ValidationFindingDto finding = ValidationFindingDto.builder()
                .findingId("SEC-001")
                .category(ValidationCategory.SECURITY)
                .severity(FindingSeverity.HIGH)
                .description("Auth issue")
                .build();

        RiskAssessmentDto risk = RiskAssessmentDto.builder()
                .riskCategory(RiskCategory.PERFORMANCE)
                .riskScore(7.0)
                .impact(6.0)
                .description("Slow query")
                .build();

        ComplianceScoreDto compliance = ComplianceScoreDto.builder()
                .principle(CompliancePrinciple.SOLID)
                .score(40.0)
                .maxScore(100.0)
                .passedRules(4)
                .failedRules(6)
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of(smell))
                .findings(List.of(finding))
                .risks(List.of(risk))
                .complianceScores(List.of(compliance))
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        Set<DebtCategory> categories = new HashSet<>();
        for (TechnicalDebtItemDto item : items) {
            categories.add(item.debtCategory());
        }
        assertThat(categories).contains(DebtCategory.ARCHITECTURE, DebtCategory.CODE,
                DebtCategory.SECURITY, DebtCategory.PERFORMANCE, DebtCategory.MAINTAINABILITY);
    }

    @Test
    void estimateDebt_nullSmellType_skipsSmell() {
        ArchitectureSmellDto smell = ArchitectureSmellDto.builder()
                .smellType(null)
                .severity(FindingSeverity.HIGH)
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of(smell))
                .findings(List.of())
                .risks(List.of())
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        assertThat(items).isEmpty();
    }

    @Test
    void estimateDebt_nullRiskCategory_skipsRisk() {
        RiskAssessmentDto risk = RiskAssessmentDto.builder()
                .riskCategory(null)
                .riskScore(5.0)
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of())
                .findings(List.of())
                .risks(List.of(risk))
                .complianceScores(List.of())
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        assertThat(items).isEmpty();
    }

    @Test
    void estimateDebt_complianceScoreAbove60_noMaintainabilityDebt() {
        ComplianceScoreDto compliance = ComplianceScoreDto.builder()
                .principle(CompliancePrinciple.SOLID)
                .score(75.0)
                .maxScore(100.0)
                .passedRules(8)
                .failedRules(2)
                .build();

        ValidationReportDto report = ValidationReportDto.builder()
                .smells(List.of())
                .findings(List.of())
                .risks(List.of())
                .complianceScores(List.of(compliance))
                .technologyChecks(List.of())
                .coverage(List.of())
                .build();

        List<TechnicalDebtItemDto> items = debtEngine.estimateDebt(projectId, report);

        List<TechnicalDebtItemDto> maintItems = items.stream()
                .filter(i -> i.debtCategory() == DebtCategory.MAINTAINABILITY)
                .toList();
        assertThat(maintItems).isEmpty();
    }
}
