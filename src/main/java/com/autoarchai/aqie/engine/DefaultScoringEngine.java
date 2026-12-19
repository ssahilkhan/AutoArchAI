package com.autoarchai.aqie.engine;

import com.autoarchai.aqie.config.QualityEngineProperties;
import com.autoarchai.aqie.dto.QualityDimensionScoreDto;
import com.autoarchai.aqie.entity.QualityDimension;
import com.autoarchai.avce.dto.*;
import com.autoarchai.model.dto.ArchitectureModelDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DefaultScoringEngine implements ScoringEngine {

    private final QualityEngineProperties properties;

    @Override
    public List<QualityDimensionScoreDto> score(UUID projectId, ValidationReportDto validationReport, ArchitectureModelDto architectureModel) {
        log.info("Scoring project={} with {} findings, {} compliance scores",
                projectId,
                validationReport != null ? validationReport.totalFindings() : 0,
                validationReport != null ? validationReport.complianceScores().size() : 0);

        List<QualityDimensionScoreDto> scores = new ArrayList<>();

        scores.add(scoreMaintainability(validationReport, architectureModel));
        scores.add(scoreScalability(validationReport, architectureModel));
        scores.add(scoreReliability(validationReport, architectureModel));
        scores.add(scoreSecurity(validationReport, architectureModel));
        scores.add(scorePerformanceReadiness(validationReport, architectureModel));
        scores.add(scoreAvailability(validationReport, architectureModel));
        scores.add(scoreModularity(validationReport, architectureModel));
        scores.add(scoreCoupling(validationReport, architectureModel));
        scores.add(scoreCohesion(validationReport, architectureModel));
        scores.add(scoreComplexity(validationReport, architectureModel));
        scores.add(scoreTechnicalDebt(validationReport));
        scores.add(scoreDeploymentReadiness(validationReport));
        scores.add(scoreExtensibility(validationReport, architectureModel));
        scores.add(scoreTestability(validationReport, architectureModel));

        return scores;
    }

    private QualityDimensionScoreDto scoreMaintainability(ValidationReportDto vr, ArchitectureModelDto am) {
        double score = 50.0;
        StringBuilder evidence = new StringBuilder();
        StringBuilder validationRefs = new StringBuilder();
        StringBuilder archRefs = new StringBuilder();

        if (vr != null) {
            double compliance = vr.overallComplianceScore() != null ? vr.overallComplianceScore() : 50.0;
            score = compliance;

            int criticalFindings = vr.criticalCount() != null ? vr.criticalCount() : 0;
            int highFindings = vr.highCount() != null ? vr.highCount() : 0;
            score -= (criticalFindings * 5.0);
            score -= (highFindings * 2.0);

            long smellCount = vr.smells() != null ? vr.smells().size() : 0;
            score -= (smellCount * 3.0);

            if (vr.complianceScores() != null) {
                for (ComplianceScoreDto cs : vr.complianceScores()) {
                    if (cs.principle() != null && cs.principle().name().contains("MAINTAINABILITY")) {
                        validationRefs.append(cs.principle()).append(";");
                        score = (score + cs.score()) / 2.0;
                    }
                    if (cs.principle() != null && cs.principle().name().contains("SOLID")) {
                        validationRefs.append(cs.principle()).append(";");
                    }
                }
            }

            evidence.append("Compliance score: ").append(compliance).append("; ");
            evidence.append("Critical findings: ").append(criticalFindings).append("; ");
            evidence.append("Smells: ").append(smellCount);
        }

        if (am != null) {
            archRefs.append("Model: ").append(am.modelName()).append("; ");
            evidence.append("; Element count: ").append(am.elementCount());
            if (am.validationErrorCount() != null && am.validationErrorCount() > 0) {
                score -= (am.validationErrorCount() * 2.0);
                evidence.append("; Validation errors: ").append(am.validationErrorCount());
            }
        }

        double weight = getWeight(QualityDimension.MAINTAINABILITY);
        double finalScore = clamp(score);
        double confidence = calculateConfidence(vr, am, 0.8);

        return QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.MAINTAINABILITY)
                .rawScore(finalScore)
                .weightedScore(finalScore * weight)
                .weight(weight)
                .evidence(evidence.toString())
                .validationReferences(validationRefs.toString())
                .architectureReferences(archRefs.toString())
                .confidence(confidence)
                .build();
    }

    private QualityDimensionScoreDto scoreScalability(ValidationReportDto vr, ArchitectureModelDto am) {
        double score = 50.0;
        StringBuilder evidence = new StringBuilder();
        StringBuilder validationRefs = new StringBuilder();
        StringBuilder archRefs = new StringBuilder();

        if (vr != null) {
            if (vr.risks() != null) {
                long scalabilityRisks = vr.risks().stream()
                        .filter(r -> r.riskCategory() != null && r.riskCategory().name().contains("SCALABILITY"))
                        .count();
                score -= (scalabilityRisks * 10.0);
                evidence.append("Scalability risks: ").append(scalabilityRisks).append("; ");
                validationRefs.append("RiskAssessment:SCALABILITY;");
            }

            if (vr.complianceScores() != null) {
                for (ComplianceScoreDto cs : vr.complianceScores()) {
                    if (cs.principle() != null && cs.principle().name().contains("SCALABILITY")) {
                        score = cs.score();
                        validationRefs.append(cs.principle()).append(";");
                        evidence.append("Compliance ").append(cs.principle()).append(": ").append(cs.score());
                    }
                }
            }

            long highCouplingSmells = vr.smells() != null ?
                    vr.smells().stream().filter(s -> s.smellType() != null && s.smellType().name().contains("HIGH_COUPLING")).count() : 0;
            score -= (highCouplingSmells * 8.0);
            if (highCouplingSmells > 0) {
                evidence.append("; High coupling smells: ").append(highCouplingSmells);
            }
        }

        if (am != null) {
            archRefs.append("Model: ").append(am.modelName());
            evidence.append("; Relationships: ").append(am.relationshipCount());
        }

        double weight = getWeight(QualityDimension.SCALABILITY);
        double finalScore = clamp(score);
        double confidence = calculateConfidence(vr, am, 0.7);

        return QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.SCALABILITY)
                .rawScore(finalScore)
                .weightedScore(finalScore * weight)
                .weight(weight)
                .evidence(evidence.toString())
                .validationReferences(validationRefs.toString())
                .architectureReferences(archRefs.toString())
                .confidence(confidence)
                .build();
    }

    private QualityDimensionScoreDto scoreReliability(ValidationReportDto vr, ArchitectureModelDto am) {
        double score = 60.0;
        StringBuilder evidence = new StringBuilder();
        StringBuilder validationRefs = new StringBuilder();

        if (vr != null) {
            if (vr.isValid() != null && vr.isValid()) {
                score += 20.0;
                evidence.append("Architecture is valid; ");
            } else {
                score -= 15.0;
                evidence.append("Architecture is NOT valid; ");
            }

            long reliabilityRisks = vr.risks() != null ?
                    vr.risks().stream().filter(r -> r.riskCategory() != null && r.riskCategory().name().contains("RELIABILITY")).count() : 0;
            score -= (reliabilityRisks * 10.0);
            evidence.append("Reliability risks: ").append(reliabilityRisks).append("; ");

            if (vr.complianceScores() != null) {
                for (ComplianceScoreDto cs : vr.complianceScores()) {
                    if (cs.principle() != null && cs.principle().name().contains("RELIABILITY")) {
                        validationRefs.append(cs.principle()).append(";");
                    }
                }
            }

            long criticalCount = vr.criticalCount() != null ? vr.criticalCount() : 0;
            score -= (criticalCount * 5.0);
        }

        double weight = getWeight(QualityDimension.RELIABILITY);
        double finalScore = clamp(score);
        double confidence = calculateConfidence(vr, am, 0.75);

        return QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.RELIABILITY)
                .rawScore(finalScore)
                .weightedScore(finalScore * weight)
                .weight(weight)
                .evidence(evidence.toString())
                .validationReferences(validationRefs.toString())
                .confidence(confidence)
                .build();
    }

    private QualityDimensionScoreDto scoreSecurity(ValidationReportDto vr, ArchitectureModelDto am) {
        double score = 55.0;
        StringBuilder evidence = new StringBuilder();
        StringBuilder validationRefs = new StringBuilder();

        if (vr != null) {
            long securityFindings = vr.findings() != null ?
                    vr.findings().stream().filter(f -> f.category() != null && f.category().name().contains("SECURITY")).count() : 0;
            score -= (securityFindings * 8.0);
            evidence.append("Security findings: ").append(securityFindings).append("; ");
            validationRefs.append("ValidationFinding:SECURITY;");

            long securityRisks = vr.risks() != null ?
                    vr.risks().stream().filter(r -> r.riskCategory() != null && r.riskCategory().name().contains("SECURITY")).count() : 0;
            score -= (securityRisks * 12.0);
            evidence.append("Security risks: ").append(securityRisks).append("; ");

            if (vr.complianceScores() != null) {
                for (ComplianceScoreDto cs : vr.complianceScores()) {
                    if (cs.principle() != null && cs.principle().name().contains("SECURITY")) {
                        score = (score + cs.score()) / 2.0;
                        validationRefs.append(cs.principle()).append(";");
                        evidence.append("Compliance ").append(cs.principle()).append(": ").append(cs.score());
                    }
                }
            }
        }

        if (am != null) {
            long securityBoundaries = am.elements() != null ?
                    am.elements().stream().filter(e -> "SECURITY_BOUNDARY".equals(e.elementType())).count() : 0;
            if (securityBoundaries > 0) {
                score += 5.0;
                evidence.append("; Security boundaries defined: ").append(securityBoundaries);
            }
        }

        double weight = getWeight(QualityDimension.SECURITY);
        double finalScore = clamp(score);
        double confidence = calculateConfidence(vr, am, 0.7);

        return QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.SECURITY)
                .rawScore(finalScore)
                .weightedScore(finalScore * weight)
                .weight(weight)
                .evidence(evidence.toString())
                .validationReferences(validationRefs.toString())
                .confidence(confidence)
                .build();
    }

    private QualityDimensionScoreDto scorePerformanceReadiness(ValidationReportDto vr, ArchitectureModelDto am) {
        double score = 50.0;
        StringBuilder evidence = new StringBuilder();
        StringBuilder validationRefs = new StringBuilder();
        StringBuilder techRefs = new StringBuilder();

        if (vr != null) {
            long perfFindings = vr.findings() != null ?
                    vr.findings().stream().filter(f -> f.category() != null && f.category().name().contains("PERFORMANCE")).count() : 0;
            score -= (perfFindings * 6.0);
            evidence.append("Performance findings: ").append(perfFindings).append("; ");

            long perfRisks = vr.risks() != null ?
                    vr.risks().stream().filter(r -> r.riskCategory() != null && r.riskCategory().name().contains("PERFORMANCE")).count() : 0;
            score -= (perfRisks * 10.0);
            evidence.append("Performance risks: ").append(perfRisks).append("; ");

            if (vr.technologyChecks() != null) {
                long incompatibleTech = vr.technologyChecks().stream()
                        .filter(t -> !Boolean.TRUE.equals(t.isCompatible()))
                        .count();
                score -= (incompatibleTech * 5.0);
                techRefs.append("TechnologyCompatibility:").append(incompatibleTech).append(" incompatible;");
                evidence.append("Incompatible technologies: ").append(incompatibleTech).append("; ");
            }

            if (vr.complianceScores() != null) {
                for (ComplianceScoreDto cs : vr.complianceScores()) {
                    if (cs.principle() != null && cs.principle().name().contains("PERFORMANCE")) {
                        validationRefs.append(cs.principle()).append(";");
                    }
                }
            }
        }

        double weight = getWeight(QualityDimension.PERFORMANCE_READINESS);
        double finalScore = clamp(score);
        double confidence = calculateConfidence(vr, am, 0.65);

        return QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.PERFORMANCE_READINESS)
                .rawScore(finalScore)
                .weightedScore(finalScore * weight)
                .weight(weight)
                .evidence(evidence.toString())
                .validationReferences(validationRefs.toString())
                .technologyReferences(techRefs.toString())
                .confidence(confidence)
                .build();
    }

    private QualityDimensionScoreDto scoreAvailability(ValidationReportDto vr, ArchitectureModelDto am) {
        double score = 55.0;
        StringBuilder evidence = new StringBuilder();
        StringBuilder validationRefs = new StringBuilder();

        if (vr != null) {
            long availRisks = vr.risks() != null ?
                    vr.risks().stream().filter(r -> r.riskCategory() != null && r.riskCategory().name().contains("AVAILABILITY")).count() : 0;
            score -= (availRisks * 12.0);
            evidence.append("Availability risks: ").append(availRisks).append("; ");
            validationRefs.append("RiskAssessment:AVAILABILITY;");

            if (vr.complianceScores() != null) {
                for (ComplianceScoreDto cs : vr.complianceScores()) {
                    if (cs.principle() != null && cs.principle().name().contains("AVAILABILITY")) {
                        score = (score + cs.score()) / 2.0;
                        validationRefs.append(cs.principle()).append(";");
                    }
                }
            }
        }

        if (am != null) {
            long eventProducers = am.elements() != null ?
                    am.elements().stream().filter(e -> "EVENT".equals(e.elementType())).count() : 0;
            if (eventProducers > 0) {
                score += 5.0;
                evidence.append("; Event-driven components: ").append(eventProducers);
            }
        }

        double weight = getWeight(QualityDimension.AVAILABILITY);
        double finalScore = clamp(score);
        double confidence = calculateConfidence(vr, am, 0.6);

        return QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.AVAILABILITY)
                .rawScore(finalScore)
                .weightedScore(finalScore * weight)
                .weight(weight)
                .evidence(evidence.toString())
                .validationReferences(validationRefs.toString())
                .confidence(confidence)
                .build();
    }

    private QualityDimensionScoreDto scoreModularity(ValidationReportDto vr, ArchitectureModelDto am) {
        double score = 50.0;
        StringBuilder evidence = new StringBuilder();
        StringBuilder archRefs = new StringBuilder();
        StringBuilder validationRefs = new StringBuilder();

        if (am != null) {
            int elements = am.elementCount() != null ? am.elementCount() : 0;
            int relationships = am.relationshipCount() != null ? am.relationshipCount() : 0;

            if (elements > 0) {
                double ratio = (double) relationships / elements;
                if (ratio < 2.0) {
                    score += 15.0;
                } else if (ratio > 4.0) {
                    score -= 15.0;
                }
                evidence.append("Element/relationship ratio: ").append(String.format("%.2f", ratio)).append("; ");
            }

            archRefs.append("Model: ").append(am.modelName());

            long moduleElements = am.elements() != null ?
                    am.elements().stream().filter(e -> "MODULE".equals(e.elementType())).count() : 0;
            long serviceElements = am.elements() != null ?
                    am.elements().stream().filter(e -> "SERVICE".equals(e.elementType())).count() : 0;
            long componentElements = am.elements() != null ?
                    am.elements().stream().filter(e -> "COMPONENT".equals(e.elementType())).count() : 0;

            long decomposed = moduleElements + serviceElements + componentElements;
            if (decomposed > 0) {
                score += 10.0;
                evidence.append("Decomposed elements (module/service/component): ").append(decomposed).append("; ");
            }
        }

        if (vr != null) {
            long orphanSmells = vr.smells() != null ?
                    vr.smells().stream().filter(s -> s.smellType() != null && s.smellType().name().contains("ORPHAN")).count() : 0;
            score -= (orphanSmells * 8.0);
            evidence.append("Orphan smells: ").append(orphanSmells).append("; ");
            validationRefs.append("SmellType:ORPHAN_COMPONENT;");
        }

        double weight = getWeight(QualityDimension.MODULARITY);
        double finalScore = clamp(score);
        double confidence = calculateConfidence(vr, am, 0.7);

        return QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.MODULARITY)
                .rawScore(finalScore)
                .weightedScore(finalScore * weight)
                .weight(weight)
                .evidence(evidence.toString())
                .validationReferences(validationRefs.toString())
                .architectureReferences(archRefs.toString())
                .confidence(confidence)
                .build();
    }

    private QualityDimensionScoreDto scoreCoupling(ValidationReportDto vr, ArchitectureModelDto am) {
        double score = 60.0;
        StringBuilder evidence = new StringBuilder();
        StringBuilder validationRefs = new StringBuilder();
        StringBuilder archRefs = new StringBuilder();

        if (vr != null) {
            long couplingSmells = vr.smells() != null ?
                    vr.smells().stream().filter(s -> s.smellType() != null &&
                            (s.smellType().name().contains("HIGH_COUPLING") || s.smellType().name().contains("CIRCULAR_DEPENDENCY")))
                    .count() : 0;
            score -= (couplingSmells * 12.0);
            evidence.append("Coupling smells: ").append(couplingSmells).append("; ");
            validationRefs.append("SmellType:HIGH_COUPLING,CIRCULAR_DEPENDENCY;");

            long godComponents = vr.smells() != null ?
                    vr.smells().stream().filter(s -> s.smellType() != null && s.smellType().name().contains("GOD_COMPONENT")).count() : 0;
            score -= (godComponents * 15.0);
            evidence.append("God components: ").append(godComponents).append("; ");
            validationRefs.append("SmellType:GOD_COMPONENT;");
        }

        if (am != null) {
            archRefs.append("Model: ").append(am.modelName());

            if (am.elements() != null && am.relationships() != null && !am.elements().isEmpty()) {
                double avgDeps = (double) am.relationships().size() / am.elements().size();
                evidence.append("Avg dependencies per element: ").append(String.format("%.2f", avgDeps)).append("; ");
                if (avgDeps > 3.0) {
                    score -= 15.0;
                } else if (avgDeps < 1.5) {
                    score += 10.0;
                }
            }
        }

        double weight = getWeight(QualityDimension.COUPLING);
        double finalScore = clamp(score);
        double confidence = calculateConfidence(vr, am, 0.75);

        return QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.COUPLING)
                .rawScore(finalScore)
                .weightedScore(finalScore * weight)
                .weight(weight)
                .evidence(evidence.toString())
                .validationReferences(validationRefs.toString())
                .architectureReferences(archRefs.toString())
                .confidence(confidence)
                .build();
    }

    private QualityDimensionScoreDto scoreCohesion(ValidationReportDto vr, ArchitectureModelDto am) {
        double score = 55.0;
        StringBuilder evidence = new StringBuilder();
        StringBuilder validationRefs = new StringBuilder();

        if (vr != null) {
            long lowCohesionSmells = vr.smells() != null ?
                    vr.smells().stream().filter(s -> s.smellType() != null && s.smellType().name().contains("LOW_COHESION")).count() : 0;
            score -= (lowCohesionSmells * 15.0);
            evidence.append("Low cohesion smells: ").append(lowCohesionSmells).append("; ");
            validationRefs.append("SmellType:LOW_COHESION;");

            long duplicateSmells = vr.smells() != null ?
                    vr.smells().stream().filter(s -> s.smellType() != null && s.smellType().name().contains("DUPLICATE_RESPONSIBILITY")).count() : 0;
            score -= (duplicateSmells * 10.0);
            evidence.append("Duplicate responsibility smells: ").append(duplicateSmells).append("; ");
            validationRefs.append("SmellType:DUPLICATE_RESPONSIBILITY;");
        }

        if (am != null && am.elements() != null) {
            long interfaceElements = am.elements().stream()
                    .filter(e -> "INTERFACE".equals(e.elementType())).count();
            if (interfaceElements > 0) {
                score += 10.0;
                evidence.append("Interfaces defined: ").append(interfaceElements).append("; ");
            }
        }

        double weight = getWeight(QualityDimension.COHESION);
        double finalScore = clamp(score);
        double confidence = calculateConfidence(vr, am, 0.7);

        return QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.COHESION)
                .rawScore(finalScore)
                .weightedScore(finalScore * weight)
                .weight(weight)
                .evidence(evidence.toString())
                .validationReferences(validationRefs.toString())
                .confidence(confidence)
                .build();
    }

    private QualityDimensionScoreDto scoreComplexity(ValidationReportDto vr, ArchitectureModelDto am) {
        double score = 60.0;
        StringBuilder evidence = new StringBuilder();
        StringBuilder validationRefs = new StringBuilder();
        StringBuilder archRefs = new StringBuilder();

        if (vr != null) {
            int totalFindings = vr.totalFindings() != null ? vr.totalFindings() : 0;
            score -= Math.min(totalFindings * 1.5, 30.0);
            evidence.append("Total findings: ").append(totalFindings).append("; ");

            long excessiveDepSmells = vr.smells() != null ?
                    vr.smells().stream().filter(s -> s.smellType() != null && s.smellType().name().contains("EXCESSIVE_DEPENDENCIES")).count() : 0;
            score -= (excessiveDepSmells * 10.0);
            evidence.append("Excessive dependency smells: ").append(excessiveDepSmells).append("; ");
            validationRefs.append("SmellType:EXCESSIVE_DEPENDENCIES;");

            long layerViolations = vr.smells() != null ?
                    vr.smells().stream().filter(s -> s.smellType() != null && s.smellType().name().contains("LAYER_VIOLATION")).count() : 0;
            score -= (layerViolations * 8.0);
            evidence.append("Layer violations: ").append(layerViolations).append("; ");
            validationRefs.append("SmellType:LAYER_VIOLATION;");
        }

        if (am != null) {
            archRefs.append("Model: ").append(am.modelName());
            evidence.append("Elements: ").append(am.elementCount()).append("; Relationships: ").append(am.relationshipCount());
        }

        double weight = getWeight(QualityDimension.COMPLEXITY);
        double finalScore = clamp(score);
        double confidence = calculateConfidence(vr, am, 0.7);

        return QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.COMPLEXITY)
                .rawScore(finalScore)
                .weightedScore(finalScore * weight)
                .weight(weight)
                .evidence(evidence.toString())
                .validationReferences(validationRefs.toString())
                .architectureReferences(archRefs.toString())
                .confidence(confidence)
                .build();
    }

    private QualityDimensionScoreDto scoreTechnicalDebt(ValidationReportDto vr) {
        double score = 65.0;
        StringBuilder evidence = new StringBuilder();
        StringBuilder validationRefs = new StringBuilder();

        if (vr != null) {
            int criticalCount = vr.criticalCount() != null ? vr.criticalCount() : 0;
            int highCount = vr.highCount() != null ? vr.highCount() : 0;
            int mediumCount = vr.mediumCount() != null ? vr.mediumCount() : 0;

            score -= (criticalCount * 8.0);
            score -= (highCount * 4.0);
            score -= (mediumCount * 1.5);
            evidence.append("Critical: ").append(criticalCount).append("; High: ").append(highCount).append("; Medium: ").append(mediumCount).append("; ");

            long smellCount = vr.smells() != null ? vr.smells().size() : 0;
            score -= (smellCount * 2.0);
            evidence.append("Smells: ").append(smellCount).append("; ");
            validationRefs.append("ArchitectureSmells:").append(smellCount).append(";");

            long riskCount = vr.risks() != null ? vr.risks().size() : 0;
            score -= (riskCount * 3.0);
            evidence.append("Risks: ").append(riskCount);
            validationRefs.append("RiskAssessments:").append(riskCount);
        }

        double weight = getWeight(QualityDimension.TECHNICAL_DEBT);
        double finalScore = clamp(score);
        double confidence = vr != null ? 0.85 : 0.3;

        return QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.TECHNICAL_DEBT)
                .rawScore(finalScore)
                .weightedScore(finalScore * weight)
                .weight(weight)
                .evidence(evidence.toString())
                .validationReferences(validationRefs.toString())
                .confidence(confidence)
                .build();
    }

    private QualityDimensionScoreDto scoreDeploymentReadiness(ValidationReportDto vr) {
        double score = 50.0;
        StringBuilder evidence = new StringBuilder();
        StringBuilder validationRefs = new StringBuilder();

        if (vr != null) {
            if (Boolean.TRUE.equals(vr.isValid())) {
                score += 20.0;
                evidence.append("Architecture valid; ");
            }

            double complianceScore = vr.overallComplianceScore() != null ? vr.overallComplianceScore() : 50.0;
            score += (complianceScore - 50.0) * 0.3;
            evidence.append("Compliance: ").append(complianceScore).append("; ");

            long techIssues = vr.technologyChecks() != null ?
                    vr.technologyChecks().stream().filter(t -> !Boolean.TRUE.equals(t.isCompatible())).count() : 0;
            score -= (techIssues * 8.0);
            evidence.append("Technology issues: ").append(techIssues).append("; ");
            validationRefs.append("TechnologyCompatibility:");

            long coverageGaps = vr.coverage() != null ?
                    vr.coverage().stream().filter(c -> !Boolean.TRUE.equals(c.isCovered())).count() : 0;
            score -= (coverageGaps * 3.0);
            evidence.append("Coverage gaps: ").append(coverageGaps);
        }

        double weight = getWeight(QualityDimension.DEPLOYMENT_READINESS);
        double finalScore = clamp(score);
        double confidence = calculateConfidence(vr, null, 0.7);

        return QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.DEPLOYMENT_READINESS)
                .rawScore(finalScore)
                .weightedScore(finalScore * weight)
                .weight(weight)
                .evidence(evidence.toString())
                .validationReferences(validationRefs.toString())
                .confidence(confidence)
                .build();
    }

    private QualityDimensionScoreDto scoreExtensibility(ValidationReportDto vr, ArchitectureModelDto am) {
        double score = 50.0;
        StringBuilder evidence = new StringBuilder();
        StringBuilder validationRefs = new StringBuilder();
        StringBuilder archRefs = new StringBuilder();

        if (am != null) {
            archRefs.append("Model: ").append(am.modelName());

            long interfaceElements = am.elements() != null ?
                    am.elements().stream().filter(e -> "INTERFACE".equals(e.elementType())).count() : 0;
            long boundedContexts = am.elements() != null ?
                    am.elements().stream().filter(e -> "BOUNDED_CONTEXT".equals(e.elementType())).count() : 0;
            long aggregates = am.elements() != null ?
                    am.elements().stream().filter(e -> "AGGREGATE".equals(e.elementType())).count() : 0;

            score += (interfaceElements * 3.0);
            score += (boundedContexts * 5.0);
            score += (aggregates * 4.0);
            evidence.append("Interfaces: ").append(interfaceElements).append("; Bounded contexts: ").append(boundedContexts).append("; Aggregates: ").append(aggregates).append("; ");
        }

        if (vr != null) {
            long missingBoundarySmells = vr.smells() != null ?
                    vr.smells().stream().filter(s -> s.smellType() != null && s.smellType().name().contains("MISSING_BOUNDARY")).count() : 0;
            score -= (missingBoundarySmells * 10.0);
            evidence.append("Missing boundaries: ").append(missingBoundarySmells).append("; ");
            validationRefs.append("SmellType:MISSING_BOUNDARY;");

            long missingInterfaceSmells = vr.smells() != null ?
                    vr.smells().stream().filter(s -> s.smellType() != null && s.smellType().name().contains("MISSING_INTERFACE")).count() : 0;
            score -= (missingInterfaceSmells * 8.0);
            evidence.append("Missing interfaces: ").append(missingInterfaceSmells);
            validationRefs.append("SmellType:MISSING_INTERFACE;");
        }

        double weight = getWeight(QualityDimension.EXTENSIBILITY);
        double finalScore = clamp(score);
        double confidence = calculateConfidence(vr, am, 0.65);

        return QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.EXTENSIBILITY)
                .rawScore(finalScore)
                .weightedScore(finalScore * weight)
                .weight(weight)
                .evidence(evidence.toString())
                .validationReferences(validationRefs.toString())
                .architectureReferences(archRefs.toString())
                .confidence(confidence)
                .build();
    }

    private QualityDimensionScoreDto scoreTestability(ValidationReportDto vr, ArchitectureModelDto am) {
        double score = 45.0;
        StringBuilder evidence = new StringBuilder();
        StringBuilder validationRefs = new StringBuilder();
        StringBuilder archRefs = new StringBuilder();

        if (am != null) {
            archRefs.append("Model: ").append(am.modelName());

            long interfaces = am.elements() != null ?
                    am.elements().stream().filter(e -> "INTERFACE".equals(e.elementType())).count() : 0;
            score += (interfaces * 4.0);
            evidence.append("Interfaces (testable seams): ").append(interfaces).append("; ");

            long services = am.elements() != null ?
                    am.elements().stream().filter(e -> "SERVICE".equals(e.elementType())).count() : 0;
            evidence.append("Services: ").append(services).append("; ");
        }

        if (vr != null) {
            long godComponents = vr.smells() != null ?
                    vr.smells().stream().filter(s -> s.smellType() != null && s.smellType().name().contains("GOD_COMPONENT")).count() : 0;
            score -= (godComponents * 12.0);
            evidence.append("God components (hard to test): ").append(godComponents).append("; ");
            validationRefs.append("SmellType:GOD_COMPONENT;");

            long circularDeps = vr.smells() != null ?
                    vr.smells().stream().filter(s -> s.smellType() != null && s.smellType().name().contains("CIRCULAR_DEPENDENCY")).count() : 0;
            score -= (circularDeps * 10.0);
            evidence.append("Circular dependencies: ").append(circularDeps).append("; ");
            validationRefs.append("SmellType:CIRCULAR_DEPENDENCY;");

            long totalFindings = vr.totalFindings() != null ? vr.totalFindings() : 0;
            score -= Math.min(totalFindings * 0.5, 15.0);
            evidence.append("Total findings impact: ").append(totalFindings);
        }

        double weight = getWeight(QualityDimension.TESTABILITY);
        double finalScore = clamp(score);
        double confidence = calculateConfidence(vr, am, 0.65);

        return QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.TESTABILITY)
                .rawScore(finalScore)
                .weightedScore(finalScore * weight)
                .weight(weight)
                .evidence(evidence.toString())
                .validationReferences(validationRefs.toString())
                .architectureReferences(archRefs.toString())
                .confidence(confidence)
                .build();
    }

    private double getWeight(QualityDimension dimension) {
        if (properties.getDimensionWeights() != null && properties.getDimensionWeights().containsKey(dimension.name())) {
            return properties.getDimensionWeights().get(dimension.name());
        }
        return dimension.getDefaultWeight();
    }

    private double clamp(double score) {
        return Math.max(0.0, Math.min(100.0, score));
    }

    private double calculateConfidence(ValidationReportDto vr, ArchitectureModelDto am, double baseConfidence) {
        double confidence = baseConfidence;
        if (vr != null) {
            confidence += 0.1;
        }
        if (am != null) {
            confidence += 0.1;
        }
        return Math.min(confidence, 1.0);
    }
}
