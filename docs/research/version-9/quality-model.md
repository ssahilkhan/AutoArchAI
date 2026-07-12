# AQIE Quality Model

## Overview

The Architecture Quality Intelligence Engine (AQIE) evaluates generated architectures across **14 quality dimensions**, producing a deterministic, reproducible quality score on a **0-100 scale**. Each dimension captures a distinct architectural quality attribute, and the overall score is a weighted average of all dimension scores.

## Quality Dimensions

| # | Dimension | Default Weight | Description |
|---|-----------|---------------|-------------|
| 1 | MAINTAINABILITY | 1.0 | Ability to modify, extend, and understand the architecture |
| 2 | SCALABILITY | 1.0 | Ability to handle increasing load and growth |
| 3 | RELIABILITY | 1.0 | Consistency and dependability of the architecture |
| 4 | SECURITY | 1.0 | Protection against threats and vulnerabilities |
| 5 | PERFORMANCE_READINESS | 1.0 | Architecture suitability for performance requirements |
| 6 | AVAILABILITY | 1.0 | Uptime and fault tolerance capabilities |
| 7 | MODULARITY | 1.0 | Degree of component independence and encapsulation |
| 8 | COUPLING | 1.0 | Degree of interdependency between components |
| 9 | COHESION | 1.0 | Degree of focus and responsibility within components |
| 10 | COMPLEXITY | 1.0 | Structural and cognitive complexity of the architecture |
| 11 | TECHNICAL_DEBT | 1.0 | Accumulated cost of shortcuts and suboptimal decisions |
| 12 | DEPLOYMENT_READINESS | 1.0 | Suitability for deployment and operations |
| 13 | EXTENSIBILITY | 1.0 | Ease of adding new features and capabilities |
| 14 | TESTABILITY | 1.0 | Ease of testing the architecture effectively |

> **Source**: `com.autoarchai.aqie.entity.QualityDimension`

## Default Weight Configuration

All dimensions default to equal weight (`1.0`), producing an unweighted arithmetic mean. Weights are configurable via Spring Boot properties under `app.aqie.dimension-weights`:

```yaml
app:
  aqie:
    dimension-weights:
      MAINTAINABILITY: 1.2
      SECURITY: 1.5
      RELIABILITY: 1.3
```

When a custom weight is provided, it overrides the default for that dimension. The `DefaultScoringEngine.getWeight()` method resolves weights:

```java
// QualityEngineProperties.java
private Map<String, Double> dimensionWeights = new HashMap<>();

// DefaultScoringEngine.java
private double getWeight(QualityDimension dimension) {
    if (properties.getDimensionWeights() != null
            && properties.getDimensionWeights().containsKey(dimension.name())) {
        return properties.getDimensionWeights().get(dimension.name());
    }
    return dimension.getDefaultWeight();
}
```

## Scoring Formula

### Per-Dimension Score

Each dimension produces a **raw score** (0-100) using a deterministic formula based on AVCE validation report data and architecture model data. The general pattern:

```
raw_score = base_score - penalty(findings) - penalty(smells) - penalty(risks) + bonus(architecture_features)
```

| Component | Description |
|-----------|-------------|
| `base_score` | Starting point (45-65 depending on dimension) |
| `penalty(findings)` | Deductions for validation findings by category/severity |
| `penalty(smells)` | Deductions for architecture smells by type |
| `penalty(risks)` | Deductions for risk assessments by category/score |
| `bonus(architecture_features)` | Additions for positive architecture patterns |

The raw score is clamped to `[0, 100]` via `Math.max(0, Math.min(100, score))`.

### Weighted Score

```
weighted_score = raw_score * weight
```

### Overall Quality Score

The overall quality score is a **weighted average** of all dimension weighted scores:

```
overall_score = SUM(weighted_score_i) / SUM(weight_i)
```

Implemented in `QualityService.calculateOverallScore()`:

```java
private double calculateOverallScore(List<QualityDimensionScoreDto> scores) {
    if (scores.isEmpty()) return 0.0;
    double totalWeightedScore = scores.stream()
            .mapToDouble(s -> s.weightedScore() != null ? s.weightedScore() : 0.0)
            .sum();
    double totalWeight = scores.stream()
            .mapToDouble(s -> s.weight() != null ? s.weight() : 1.0)
            .sum();
    return totalWeight > 0 ? totalWeightedScore / totalWeight : 0.0;
}
```

## Confidence Calculation

Each dimension score includes a **confidence value** (0.0 - 1.0) reflecting the availability of input data:

```java
private double calculateConfidence(ValidationReportDto vr, ArchitectureModelDto am, double baseConfidence) {
    double confidence = baseConfidence;
    if (vr != null) confidence += 0.1;
    if (am != null) confidence += 0.1;
    return Math.min(confidence, 1.0);
}
```

| Input Available | Confidence Modifier |
|-----------------|-------------------|
| Neither VR nor AM | baseConfidence only |
| Validation Report only | baseConfidence + 0.1 |
| Architecture Model only | baseConfidence + 0.1 |
| Both VR and AM | baseConfidence + 0.2 |

Each dimension has a different base confidence reflecting the strength of its data sources.

## Evidence Model

Every dimension score includes structured evidence:

```
QualityDimensionScoreDto
├── dimension: QualityDimension
├── rawScore: double
├── weightedScore: double
├── weight: double
├── confidence: double
├── evidence: String          (human-readable findings)
├── validationReferences: String  (refs to AVCE validation data)
├── architectureReferences: String (refs to architecture model)
└── technologyReferences: String   (refs to technology checks)
```

## Score Interpretation

| Range | Interpretation | CSS Class |
|-------|---------------|-----------|
| 70-100 | Good quality | `score-good` (green) |
| 40-69 | Warning - needs improvement | `score-warn` (yellow) |
| 0-39 | Critical - major quality issues | `score-bad` (red) |

## Deterministic Guarantee

The quality model is **entirely deterministic** -- no AI or LLM calls are made during scoring. Given identical inputs (validation report + architecture model), the output is guaranteed to be identical. This enables reliable regression tracking across evaluations.

AI explanations are optionally available via the `aiExplanationsEnabled` configuration flag (`app.aqie.ai-explanations-enabled`), but this is additive and never affects scoring.
