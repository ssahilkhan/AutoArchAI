# AQIE Scoring Algorithm

## Overview

The `DefaultScoringEngine` implements the `ScoringEngine` interface and provides **deterministic, rule-based scoring** across 14 quality dimensions. It consumes two input sources and produces structured dimension scores.

## Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                    DefaultScoringEngine                       │
│                                                              │
│  Input:                                                      │
│  ┌─────────────────────┐  ┌──────────────────────────────┐  │
│  │ ValidationReportDto │  │ ArchitectureModelDto         │  │
│  │ (from AVCE)         │  │ (from ArchitectureService)   │  │
│  └─────────┬───────────┘  └──────────────┬───────────────┘  │
│            │                              │                  │
│            ▼                              ▼                  │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              14 Dimension Scorers                     │   │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌────────┐  │   │
│  │  │Maintaina-│ │Scalabi-  │ │Reliabi-  │ │Security│  │   │
│  │  │bility    │ │lity      │ │lity      │ │        │  │   │
│  │  └──────────┘ └──────────┘ └──────────┘ └────────┘  │   │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌────────┐  │   │
│  │  │Perform.  │ │Availa-   │ │Modula-   │ │Coupling│  │   │
│  │  │Readiness │ │bility    │ │rity      │ │        │  │   │
│  │  └──────────┘ └──────────┘ └──────────┘ └────────┘  │   │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌────────┐  │   │
│  │  │Cohesion  │ │Complexity│ │Technical │ │Deploym.│  │   │
│  │  │          │ │          │ │Debt      │ │Readines│  │   │
│  │  └──────────┘ └──────────┘ └──────────┘ └────────┘  │   │
│  │  ┌──────────┐ ┌──────────┐                            │   │
│  │  │Extensi-  │ │Testabi-  │                            │   │
│  │  │bility    │ │lity      │                            │   │
│  │  └──────────┘ └──────────┘                            │   │
│  └──────────────────────────────────────────────────────┘   │
│                           │                                  │
│                           ▼                                  │
│  Output: List<QualityDimensionScoreDto>                     │
└──────────────────────────────────────────────────────────────┘
```

## Input Sources

### ValidationReportDto (from AVCE)

The validation report provides the primary scoring data:

| Field | Type | Used By |
|-------|------|---------|
| `overallComplianceScore` | Double | Maintainability, Deployment Readiness |
| `isValid` | Boolean | Reliability, Deployment Readiness |
| `findings` | List<ValidationFindingDto> | Security, Performance, Testability, Complexity |
| `criticalCount` | Integer | Maintainability, Reliability, Technical Debt |
| `highCount` | Integer | Technical Debt |
| `mediumCount` | Integer | Technical Debt |
| `totalFindings` | Integer | Complexity, Testability |
| `smells` | List<ArchitectureSmellDto> | All structural dimensions |
| `risks` | List<RiskAssessmentDto> | Scalability, Reliability, Security, Performance, Availability |
| `complianceScores` | List<ComplianceScoreDto> | Most dimensions |
| `technologyChecks` | List<TechnologyCompatibilityDto> | Performance, Deployment |
| `coverage` | List<RequirementCoverageDto> | Deployment Readiness |

### ArchitectureModelDto (from ArchitectureService)

Provides structural model data:

| Field | Type | Used By |
|-------|------|---------|
| `elementCount` | Integer | Maintainability, Complexity |
| `relationshipCount` | Integer | Modularity, Scalability, Complexity |
| `elements` | List<ArchitectureElementDto> | Security, Availability, Modularity, Cohesion, Extensibility, Testability |
| `relationships` | List<ArchitectureRelationshipDto> | Coupling |
| `modelName` | String | Evidence references |
| `validationErrorCount` | Integer | Maintainability |

## Scoring Algorithm Per Dimension

### General Pattern

```java
private QualityDimensionScoreDto scoreDimension(ValidationReportDto vr, ArchitectureModelDto am) {
    double score = BASE_SCORE;            // Starting point
    StringBuilder evidence = new StringBuilder();

    // 1. Apply deductions from validation findings
    // 2. Apply deductions from architecture smells
    // 3. Apply deductions from risk assessments
    // 4. Apply bonuses from architecture model patterns
    // 5. Blend with compliance scores where available

    double weight = getWeight(DIMENSION);
    double finalScore = clamp(score);
    double confidence = calculateConfidence(vr, am, BASE_CONFIDENCE);

    return QualityDimensionScoreDto.builder()
            .dimension(DIMENSION)
            .rawScore(finalScore)
            .weightedScore(finalScore * weight)
            .weight(weight)
            .evidence(evidence.toString())
            .confidence(confidence)
            .build();
}
```

### Dimension Base Scores

| Dimension | Base Score | Rationale |
|-----------|-----------|-----------|
| MAINTAINABILITY | 50.0 | Neutral; compliance-driven |
| SCALABILITY | 50.0 | Neutral; risk-driven |
| RELIABILITY | 60.0 | Slightly optimistic; penalized by invalidity |
| SECURITY | 55.0 | Slightly optimistic; findings-driven |
| PERFORMANCE_READINESS | 50.0 | Neutral; findings + tech-driven |
| AVAILABILITY | 55.0 | Slightly optimistic; risk-driven |
| MODULARITY | 50.0 | Neutral; structural-ratio-driven |
| COUPLING | 60.0 | Slightly optimistic; smell-driven |
| COHESION | 55.0 | Slightly optimistic; smell-driven |
| COMPLEXITY | 60.0 | Slightly optimistic; finding-driven |
| TECHNICAL_DEBT | 65.0 | Conservative start; heavily penalized |
| DEPLOYMENT_READINESS | 50.0 | Neutral; compliance + validity-driven |
| EXTENSIBILITY | 50.0 | Neutral; architecture-pattern-driven |
| TESTABILITY | 45.0 | Conservative; structural-driven |

### Penalty Patterns

Deductions follow established patterns from AVCE entities:

| AVCE Entity | Penalty Pattern | Example |
|-------------|----------------|---------|
| Findings by category | `count * penalty_per_finding` | `securityFindings * 8.0` |
| Smells by type | `count * penalty_per_smell` | `couplingSmells * 12.0` |
| Risks by category | `count * penalty_per_risk` | `scalabilityRisks * 10.0` |
| Risk score mapping | `riskScoreToSeverity` | `riskScore >= 8.0 -> CRITICAL` |
| Compliance blend | `(score + complianceScore) / 2.0` | Averaging with compliance |
| Tech incompatibility | `count * penalty_per_issue` | `incompatibleTech * 5.0` |

### Compliance Score Blending

When a compliance score matches a dimension's principle, it is blended:

```java
score = (score + cs.score()) / 2.0;
```

This averages the calculated score with the compliance engine's assessment, providing dual-source validation.

## Evidence Collection

Each dimension collects evidence as semicolon-delimited key-value strings:

```
"Compliance score: 72.5; Critical findings: 2; Smells: 3; Element count: 15"
```

Evidence references are categorized into:

| Reference Type | Purpose |
|---------------|---------|
| `validationReferences` | Links to AVCE compliance principles, smell types, risk categories |
| `architectureReferences` | Links to architecture model elements and counts |
| `technologyReferences` | Links to technology compatibility checks |

## Confidence Calculation

```java
private double calculateConfidence(ValidationReportDto vr, ArchitectureModelDto am, double baseConfidence) {
    double confidence = baseConfidence;
    if (vr != null) confidence += 0.1;
    if (am != null) confidence += 0.1;
    return Math.min(confidence, 1.0);
}
```

### Base Confidence by Dimension

| Dimension | Base Confidence | Max (VR+AM) |
|-----------|----------------|-------------|
| MAINTAINABILITY | 0.80 | 1.00 |
| SCALABILITY | 0.70 | 0.90 |
| RELIABILITY | 0.75 | 0.95 |
| SECURITY | 0.70 | 0.90 |
| PERFORMANCE_READINESS | 0.65 | 0.85 |
| AVAILABILITY | 0.60 | 0.80 |
| MODULARITY | 0.70 | 0.90 |
| COUPLING | 0.75 | 0.95 |
| COHESION | 0.70 | 0.90 |
| COMPLEXITY | 0.70 | 0.90 |
| TECHNICAL_DEBT | 0.85 (hardcoded) | 0.85 (no AM dependency) |
| DEPLOYMENT_READINESS | 0.70 | 0.80 (no AM param) |
| EXTENSIBILITY | 0.65 | 0.85 |
| TESTABILITY | 0.65 | 0.85 |

## Score Clamping

All raw scores are clamped to the valid range:

```java
private double clamp(double score) {
    return Math.max(0.0, Math.min(100.0, score));
}
```

This prevents negative scores or scores exceeding 100, regardless of how many deductions accumulate.

## Weighted Score Calculation

```java
weightedScore = rawScore * weight;
```

The weight is resolved from `QualityEngineProperties.dimensionWeights`, falling back to `dimension.getDefaultWeight()` (1.0).

## Execution Flow

```
1. QualityService.evaluate(projectId, validationReportId)
   │
   ├── validationService.getLatestReport(projectId)
   ├── architectureService.getModel(projectId)
   │
   ├── scoringEngine.score(projectId, vr, am)
   │   ├── scoreMaintainability(vr, am)
   │   ├── scoreScalability(vr, am)
   │   ├── scoreReliability(vr, am)
   │   ├── scoreSecurity(vr, am)
   │   ├── scorePerformanceReadiness(vr, am)
   │   ├── scoreAvailability(vr, am)
   │   ├── scoreModularity(vr, am)
   │   ├── scoreCoupling(vr, am)
   │   ├── scoreCohesion(vr, am)
   │   ├── scoreComplexity(vr, am)
   │   ├── scoreTechnicalDebt(vr)
   │   ├── scoreDeploymentReadiness(vr)
   │   ├── scoreExtensibility(vr, am)
   │   └── scoreTestability(vr, am)
   │
   ├── technicalDebtEngine.estimateDebt(projectId, vr)
   ├── recommendationEngine.generateRecommendations(scores, debtItems)
   │
   ├── calculateOverallScore(scores)
   └── persist results
```
