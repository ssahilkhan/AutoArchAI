# AQIE Evaluation Methodology

## Overview

The Architecture Quality Intelligence Engine (AQIE) provides deterministic quality evaluation for generated architectures. It sits at the end of the AutoArchAI processing pipeline and consumes outputs from all upstream modules to produce quantifiable quality metrics.

## Processing Pipeline

```
┌─────┐    ┌──────┐    ┌───────┐    ┌─────┐    ┌─────┐    ┌──────┐    ┌──────┐
│ RIM │───>│ HRRE │───>│ ESADE │───>│ IAME│───>│ ITRE│───>│ AVCE │───>│ AQIE │
└─────┘    └──────┘    └───────┘    └─────┘    └─────┘    └──────┘    └──────┘

RIM  - Requirement Intelligence Module
HRRE - Hybrid Requirement Reasoning Engine
ESADE - Expert System Architecture Decision Engine
IAME - Intelligent Architecture Model Engine
ITRE - Intelligent Technology Recommendation Engine
AVCE - Architecture Validation & Compliance Engine
AQIE - Architecture Quality Intelligence Engine
```

### Module Responsibilities

| Module | Responsibility | AQIE Dependency |
|--------|---------------|-----------------|
| **RIM** | Document parsing, requirement extraction | Indirect (via downstream modules) |
| **HRRE** | Requirement classification and reasoning | Indirect (via downstream modules) |
| **ESADE** | Architecture decision-making | Indirect (via IAME output) |
| **IAME** | Architecture model generation | Produces `ArchitectureModelDto` |
| **ITRE** | Technology stack recommendation | Indirect (via AVCE tech checks) |
| **AVCE** | Architecture validation and compliance | Produces `ValidationReportDto` |
| **AQIE** | Quality evaluation and scoring | Consumes AVCE + IAME outputs |

## AQIE Data Flow

```
┌──────────────────────────────────────────────────────────────────┐
│                       AQIE Pipeline                               │
│                                                                  │
│  1. QualityService.evaluate(projectId, validationReportId)       │
│     │                                                            │
│     ├── 2. Fetch ValidationReportDto                             │
│     │      (from ValidationService / AVCE)                       │
│     │                                                            │
│     ├── 3. Fetch ArchitectureModelDto                            │
│     │      (from ArchitectureService / IAME)                     │
│     │                                                            │
│     ├── 4. ScoringEngine.score(vr, am)                           │
│     │      └── 14 dimension scorers → QualityDimensionScoreDto[] │
│     │                                                            │
│     ├── 5. TechnicalDebtEngine.estimateDebt(vr)                  │
│     │      └── 6 debt analyzers → TechnicalDebtItemDto[]         │
│     │                                                            │
│     ├── 6. RecommendationEngine.generateRecommendations(...)     │
│     │      └── QualityRecommendationDto[]                        │
│     │                                                            │
│     ├── 7. Calculate overall quality score                       │
│     │      └── Weighted average of dimension scores              │
│     │                                                            │
│     ├── 8. Persist evaluation (NEVER overwrite historical)       │
│     │      └── QualityEvaluation + dimension scores +            │
│     │          debt items + recommendations                      │
│     │                                                            │
│     └── 9. Return QualityEvaluationDto                           │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
```

## How AQIE Consumes Upstream Outputs

### From AVCE (ValidationReportDto)

The primary data source for AQIE scoring:

```
ValidationReportDto
├── overallComplianceScore  → Maintainability, Deployment Readiness
├── isValid                 → Reliability, Deployment Readiness
├── findings[]              → Security, Performance, Technical Debt, Testability, Complexity
├── criticalCount           → Maintainability, Reliability, Technical Debt
├── highCount               → Technical Debt
├── mediumCount             → Technical Debt
├── totalFindings           → Complexity, Testability
├── smells[]                → All structural dimensions (Modularity through Extensibility)
├── risks[]                 → Scalability, Reliability, Security, Performance, Availability
├── complianceScores[]      → Most dimensions (blended or referenced)
├── technologyChecks[]      → Performance Readiness, Deployment Readiness
└── coverage[]              → Deployment Readiness
```

### From IAME (ArchitectureModelDto)

Supplementary structural data:

```
ArchitectureModelDto
├── elementCount            → Maintainability, Modularity, Complexity
├── relationshipCount       → Modularity, Scalability, Complexity
├── elements[]              → Security, Availability, Modularity, Cohesion, Extensibility, Testability
├── relationships[]         → Coupling
├── modelName               → Evidence references
└── validationErrorCount    → Maintainability
```

## Deterministic Guarantee

### Principle: No AI in Scoring

AQIE scoring is **100% deterministic**. The following constraints are enforced:

1. **No LLM calls** during dimension scoring -- all calculations use arithmetic operations on validated input data
2. **No randomization** -- no stochastic algorithms, no UUIDs in scoring, no time-dependent values
3. **No external service calls** during scoring -- all data is pre-fetched before scoring begins
4. **Reproducibility** -- given identical `ValidationReportDto` and `ArchitectureModelDto` inputs, the output is guaranteed to be identical

### AI as Optional Explanation Layer

AI can be enabled for generating human-readable explanations via the `aiExplanationsEnabled` configuration flag:

```yaml
app:
  aqie:
    ai-explanations-enabled: false   # default: disabled
```

When enabled, AI is used **only** for:
- Generating natural language summaries of dimension scores
- Providing contextual explanations for recommendations
- Suggesting improvement strategies (additive to deterministic recommendations)

AI-generated content is **never** used for:
- Scoring calculations
- Severity determination
- Priority assignment
- Debt categorization

### Verification

To verify deterministic behavior:

```bash
# Run evaluation twice for the same project
curl -X POST /api/projects/{id}/quality
curl -X POST /api/projects/{id}/quality

# Compare results -- scores must be identical
curl /api/projects/{id}/quality/history
```

## Historical Evaluation Storage

### Never Overwrite Policy

Every quality evaluation is stored as a **new record**. Previous evaluations are never modified or deleted:

```java
// QualityService.evaluate() always creates a new evaluation
QualityEvaluation evaluation = QualityEvaluation.builder()
        .projectId(projectId)
        .validationReportId(validationReportId)
        .evaluationStatus(EvaluationStatus.RUNNING)
        .build();
evaluation = evaluationRepository.save(evaluation);  // new UUID
```

### Evaluation History

Retrieved via:

```
GET /api/projects/{projectId}/quality/history
```

Returns all evaluations ordered by creation date (most recent first), enabling:

- Quality score trend analysis over time
- Regression detection (score decreases between evaluations)
- Debt accumulation tracking
- Recommendation effectiveness measurement

### Data Model

```
QualityEvaluation (historical record)
├── id: UUID (unique per evaluation)
├── projectId: UUID
├── validationReportId: UUID
├── evaluationStatus: EvaluationStatus
├── overallQualityScore: double
├── totalDimensionsEvaluated: int
├── totalRecommendations: int
├── totalDebtItems: int
├── executionTimeMs: long
├── createdAt: timestamp
└── errorMessage: String (if failed)
```

## Metrics and Monitoring

AQIE tracks operational metrics via `AqieMetrics`:

| Metric | Description |
|--------|-------------|
| `aqie.evaluation.execution.time` | Execution time per evaluation |
| `aqie.evaluation.dimensions` | Number of dimensions evaluated |
| `aqie.evaluation.recommendations` | Number of recommendations generated |
| `aqie.evaluation.debt.items` | Number of debt items found |
| `aqie.evaluation.failures` | Count of failed evaluations |
| `aqie.report.generated` | Count of reports generated |

## Report Generation

Reports can be generated in 4 formats:

| Format | Endpoint Parameter | Description |
|--------|-------------------|-------------|
| JSON | `format=JSON` | Structured JSON (default) |
| YAML | `format=YAML` | YAML serialization |
| Markdown | `format=MARKDOWN` | Human-readable markdown with tables |
| HTML | `format=HTML` | Styled HTML with CSS color-coding |

## REST API Summary

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/projects/{id}/quality` | Trigger new quality evaluation |
| `GET` | `/api/projects/{id}/quality` | Get latest evaluation |
| `GET` | `/api/projects/{id}/quality/history` | Get all evaluations |
| `GET` | `/api/projects/{id}/quality/report?format=` | Generate report |
| `GET` | `/api/projects/{id}/quality/recommendations` | Get recommendations |
| `GET` | `/api/projects/{id}/quality/metrics` | Get aggregated metrics |

## Configuration Reference

```yaml
app:
  aqie:
    default-weight: 1.0
    min-confidence: 0.0
    max-confidence: 1.0
    ai-explanations-enabled: false
    dimension-weights:
      MAINTAINABILITY: 1.0
      SECURITY: 1.5
      # ... custom weights per dimension
    debt-estimation:
      critical-impact-threshold: 8.0
      high-impact-threshold: 6.0
      medium-impact-threshold: 4.0
      base-effort-hours-critical: 40.0
      base-effort-hours-high: 20.0
      base-effort-hours-medium: 8.0
      base-effort-hours-low: 2.0
```
