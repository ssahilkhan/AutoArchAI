package com.autoarchai.aqie.engine;

import com.autoarchai.aqie.config.QualityEngineProperties;
import com.autoarchai.aqie.dto.TechnicalDebtItemDto;
import com.autoarchai.aqie.entity.DebtCategory;
import com.autoarchai.aqie.entity.DebtSeverity;
import com.autoarchai.aqie.entity.RecommendationPriority;
import com.autoarchai.avce.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DefaultTechnicalDebtEngine implements TechnicalDebtEngine {

    private final QualityEngineProperties properties;

    @Override
    public List<TechnicalDebtItemDto> estimateDebt(UUID projectId, ValidationReportDto validationReport) {
        log.info("Estimating technical debt for project={}", projectId);
        List<TechnicalDebtItemDto> debtItems = new ArrayList<>();

        if (validationReport == null) {
            return debtItems;
        }

        debtItems.addAll(analyzeArchitectureDebt(validationReport));
        debtItems.addAll(analyzeCodeDebt(validationReport));
        debtItems.addAll(analyzeTechnologyDebt(validationReport));
        debtItems.addAll(analyzeSecurityDebt(validationReport));
        debtItems.addAll(analyzePerformanceDebt(validationReport));
        debtItems.addAll(analyzeMaintainabilityDebt(validationReport));

        return debtItems;
    }

    private List<TechnicalDebtItemDto> analyzeArchitectureDebt(ValidationReportDto vr) {
        List<TechnicalDebtItemDto> items = new ArrayList<>();

        if (vr.smells() != null) {
            for (ArchitectureSmellDto smell : vr.smells()) {
                if (smell.smellType() == null) continue;

                String type = smell.smellType().name();
                DebtSeverity severity = mapSmellSeverity(smell.severity());
                double impact = severityToImpact(severity);
                double effort = estimateEffort(severity);

                items.add(TechnicalDebtItemDto.builder()
                        .debtCategory(DebtCategory.ARCHITECTURE)
                        .title("Architecture smell: " + formatEnumName(type))
                        .description(smell.description() != null ? smell.description() : "Architecture smell detected: " + type)
                        .severity(severity)
                        .impact(impact)
                        .estimatedEffortHours(effort)
                        .priority(severityToPriority(severity))
                        .affectedComponents(smell.componentName() != null ? List.of(smell.componentName()) : List.of())
                        .evidence(smell.evidence())
                        .recommendation(smell.recommendedFix())
                        .build());
            }
        }

        if (vr.risks() != null) {
            for (RiskAssessmentDto risk : vr.risks()) {
                if (risk.riskCategory() == null) continue;

                if ("MAINTAINABILITY".equals(risk.riskCategory().name()) || "RELIABILITY".equals(risk.riskCategory().name())) {
                    DebtSeverity severity = riskScoreToSeverity(risk.riskScore());
                    items.add(TechnicalDebtItemDto.builder()
                            .debtCategory(DebtCategory.ARCHITECTURE)
                            .title("Architecture risk: " + formatEnumName(risk.riskCategory().name()))
                            .description(risk.description())
                            .severity(severity)
                            .impact(risk.impact() != null ? risk.impact() : 5.0)
                            .estimatedEffortHours(estimateEffort(severity))
                            .priority(severityToPriority(severity))
                            .affectedComponents(risk.affectedComponents() != null ? List.of(risk.affectedComponents().split(",")) : List.of())
                            .evidence("Risk score: " + risk.riskScore())
                            .recommendation(risk.mitigation())
                            .build());
                }
            }
        }

        return items;
    }

    private List<TechnicalDebtItemDto> analyzeCodeDebt(ValidationReportDto vr) {
        List<TechnicalDebtItemDto> items = new ArrayList<>();

        if (vr.smells() != null) {
            for (ArchitectureSmellDto smell : vr.smells()) {
                if (smell.smellType() == null) continue;
                String type = smell.smellType().name();

                if (type.contains("GOD_COMPONENT") || type.contains("DUPLICATE_RESPONSIBILITY") || type.contains("LOW_COHESION")) {
                    DebtSeverity severity = mapSmellSeverity(smell.severity());
                    items.add(TechnicalDebtItemDto.builder()
                            .debtCategory(DebtCategory.CODE)
                            .title("Code quality issue: " + formatEnumName(type))
                            .description(smell.description() != null ? smell.description() : "Code quality issue detected")
                            .severity(severity)
                            .impact(severityToImpact(severity))
                            .estimatedEffortHours(estimateEffort(severity))
                            .priority(severityToPriority(severity))
                            .affectedComponents(smell.componentName() != null ? List.of(smell.componentName()) : List.of())
                            .evidence(smell.evidence())
                            .recommendation(smell.recommendedFix())
                            .build());
                }
            }
        }

        return items;
    }

    private List<TechnicalDebtItemDto> analyzeTechnologyDebt(ValidationReportDto vr) {
        List<TechnicalDebtItemDto> items = new ArrayList<>();

        if (vr.technologyChecks() != null) {
            for (TechnologyCompatibilityDto tech : vr.technologyChecks()) {
                if (!Boolean.TRUE.equals(tech.isCompatible())) {
                    items.add(TechnicalDebtItemDto.builder()
                            .debtCategory(DebtCategory.TECHNOLOGY)
                            .title("Technology incompatibility: " + tech.technologyA() + " + " + tech.technologyB())
                            .description(tech.description() != null ? tech.description() : "Technology compatibility issue detected")
                            .severity(DebtSeverity.HIGH)
                            .impact(7.0)
                            .estimatedEffortHours(20.0)
                            .priority(RecommendationPriority.HIGH)
                            .affectedComponents(List.of(tech.technologyA(), tech.technologyB()))
                            .evidence("Incompatible: " + tech.technologyA() + " with " + tech.technologyB())
                            .recommendation(tech.recommendation())
                            .build());
                }
            }
        }

        return items;
    }

    private List<TechnicalDebtItemDto> analyzeSecurityDebt(ValidationReportDto vr) {
        List<TechnicalDebtItemDto> items = new ArrayList<>();

        if (vr.findings() != null) {
            for (ValidationFindingDto finding : vr.findings()) {
                if (finding.category() != null && finding.category().name().contains("SECURITY")) {
                    DebtSeverity severity = mapFindingSeverity(finding.severity());
                    items.add(TechnicalDebtItemDto.builder()
                            .debtCategory(DebtCategory.SECURITY)
                            .title("Security finding: " + finding.findingId())
                            .description(finding.description())
                            .severity(severity)
                            .impact(severityToImpact(severity))
                            .estimatedEffortHours(estimateEffort(severity))
                            .priority(severityToPriority(severity))
                            .affectedComponents(finding.affectedComponents())
                            .evidence(finding.evidence())
                            .recommendation(finding.recommendedFix())
                            .build());
                }
            }
        }

        if (vr.risks() != null) {
            for (RiskAssessmentDto risk : vr.risks()) {
                if (risk.riskCategory() != null && "SECURITY".equals(risk.riskCategory().name())) {
                    DebtSeverity severity = riskScoreToSeverity(risk.riskScore());
                    items.add(TechnicalDebtItemDto.builder()
                            .debtCategory(DebtCategory.SECURITY)
                            .title("Security risk")
                            .description(risk.description())
                            .severity(severity)
                            .impact(risk.impact() != null ? risk.impact() : 5.0)
                            .estimatedEffortHours(estimateEffort(severity))
                            .priority(severityToPriority(severity))
                            .affectedComponents(risk.affectedComponents() != null ? List.of(risk.affectedComponents().split(",")) : List.of())
                            .evidence("Risk score: " + risk.riskScore())
                            .recommendation(risk.mitigation())
                            .build());
                }
            }
        }

        return items;
    }

    private List<TechnicalDebtItemDto> analyzePerformanceDebt(ValidationReportDto vr) {
        List<TechnicalDebtItemDto> items = new ArrayList<>();

        if (vr.risks() != null) {
            for (RiskAssessmentDto risk : vr.risks()) {
                if (risk.riskCategory() != null && "PERFORMANCE".equals(risk.riskCategory().name())) {
                    DebtSeverity severity = riskScoreToSeverity(risk.riskScore());
                    items.add(TechnicalDebtItemDto.builder()
                            .debtCategory(DebtCategory.PERFORMANCE)
                            .title("Performance risk")
                            .description(risk.description())
                            .severity(severity)
                            .impact(risk.impact() != null ? risk.impact() : 5.0)
                            .estimatedEffortHours(estimateEffort(severity))
                            .priority(severityToPriority(severity))
                            .affectedComponents(risk.affectedComponents() != null ? List.of(risk.affectedComponents().split(",")) : List.of())
                            .evidence("Risk score: " + risk.riskScore())
                            .recommendation(risk.mitigation())
                            .build());
                }
            }
        }

        if (vr.findings() != null) {
            for (ValidationFindingDto finding : vr.findings()) {
                if (finding.category() != null && finding.category().name().contains("PERFORMANCE")) {
                    DebtSeverity severity = mapFindingSeverity(finding.severity());
                    items.add(TechnicalDebtItemDto.builder()
                            .debtCategory(DebtCategory.PERFORMANCE)
                            .title("Performance finding: " + finding.findingId())
                            .description(finding.description())
                            .severity(severity)
                            .impact(severityToImpact(severity))
                            .estimatedEffortHours(estimateEffort(severity))
                            .priority(severityToPriority(severity))
                            .affectedComponents(finding.affectedComponents())
                            .evidence(finding.evidence())
                            .recommendation(finding.recommendedFix())
                            .build());
                }
            }
        }

        return items;
    }

    private List<TechnicalDebtItemDto> analyzeMaintainabilityDebt(ValidationReportDto vr) {
        List<TechnicalDebtItemDto> items = new ArrayList<>();

        if (vr.complianceScores() != null) {
            for (ComplianceScoreDto cs : vr.complianceScores()) {
                if (cs.principle() != null && cs.score() != null && cs.score() < 60.0) {
                    DebtSeverity severity = cs.score() < 30.0 ? DebtSeverity.HIGH : DebtSeverity.MEDIUM;
                    items.add(TechnicalDebtItemDto.builder()
                            .debtCategory(DebtCategory.MAINTAINABILITY)
                            .title("Low compliance: " + formatEnumName(cs.principle().name()))
                            .description("Compliance score " + cs.score() + "/" + cs.maxScore() + " for " + cs.principle().name())
                            .severity(severity)
                            .impact(10.0 - (cs.score() / 10.0))
                            .estimatedEffortHours(estimateEffort(severity))
                            .priority(severityToPriority(severity))
                            .evidence("Score: " + cs.score() + "/" + cs.maxScore() + "; Passed: " + cs.passedRules() + "; Failed: " + cs.failedRules())
                            .recommendation(cs.details())
                            .build());
                }
            }
        }

        return items;
    }

    private DebtSeverity mapSmellSeverity(com.autoarchai.avce.entity.FindingSeverity avceSeverity) {
        if (avceSeverity == null) return DebtSeverity.MEDIUM;
        return switch (avceSeverity) {
            case CRITICAL -> DebtSeverity.CRITICAL;
            case HIGH -> DebtSeverity.HIGH;
            case MEDIUM -> DebtSeverity.MEDIUM;
            case LOW, INFO -> DebtSeverity.LOW;
        };
    }

    private DebtSeverity mapFindingSeverity(com.autoarchai.avce.entity.FindingSeverity avceSeverity) {
        return mapSmellSeverity(avceSeverity);
    }

    private DebtSeverity riskScoreToSeverity(Double riskScore) {
        if (riskScore == null) return DebtSeverity.MEDIUM;
        if (riskScore >= 8.0) return DebtSeverity.CRITICAL;
        if (riskScore >= 6.0) return DebtSeverity.HIGH;
        if (riskScore >= 4.0) return DebtSeverity.MEDIUM;
        return DebtSeverity.LOW;
    }

    private double severityToImpact(DebtSeverity severity) {
        return switch (severity) {
            case CRITICAL -> 9.0;
            case HIGH -> 7.0;
            case MEDIUM -> 5.0;
            case LOW -> 2.0;
        };
    }

    private double estimateEffort(DebtSeverity severity) {
        QualityEngineProperties.DebtEstimation est = properties.getDebtEstimation();
        return switch (severity) {
            case CRITICAL -> est.getBaseEffortHoursCritical();
            case HIGH -> est.getBaseEffortHoursHigh();
            case MEDIUM -> est.getBaseEffortHoursMedium();
            case LOW -> est.getBaseEffortHoursLow();
        };
    }

    private RecommendationPriority severityToPriority(DebtSeverity severity) {
        return switch (severity) {
            case CRITICAL -> RecommendationPriority.CRITICAL;
            case HIGH -> RecommendationPriority.HIGH;
            case MEDIUM -> RecommendationPriority.MEDIUM;
            case LOW -> RecommendationPriority.LOW;
        };
    }

    private String formatEnumName(String name) {
        String formatted = name.replace("_", " ").toLowerCase();
        return Character.toUpperCase(formatted.charAt(0)) + formatted.substring(1);
    }
}
