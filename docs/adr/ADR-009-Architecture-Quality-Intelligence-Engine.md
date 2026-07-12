# ADR-009: Architecture Quality Intelligence Engine

## Status

Accepted

## Date

2026-07-11

## Context

The AutoArchAI pipeline generates architecture models from requirements through a series of modules (RIM, HRRE, ESADE, IAME, ITRE). The AVCE module validates these architectures against rules and compliance principles. However, there is no centralized mechanism to:

1. Quantify overall architecture quality across multiple dimensions
2. Track technical debt accumulation over time
3. Generate actionable improvement recommendations
4. Provide historical trend analysis for quality regressions
5. Produce stakeholder-ready quality reports

Without a quality intelligence layer, teams must manually interpret validation reports and cannot objectively compare architecture alternatives or track improvement over time.

## Decision

Build the **Architecture Quality Intelligence Engine (AQIE)** as a deterministic scoring engine that consumes AVCE validation reports and IAME architecture models.

### Module Identity

| Property | Value |
|----------|-------|
| Module | `com.autoarchai.aqie` |
| Flyway Migration | `V9__aqie.sql` |
| Package | `com.autoarchai.aqie` |

### Architecture

```
┌──────────────────────────────────────────────────────────────────┐
│                         AQIE Module                               │
│                                                                  │
│  ┌──────────────┐  ┌──────────────────┐  ┌──────────────────┐   │
│  │   Scoring    │  │ Technical Debt   │  │  Recommendation  │   │
│  │   Engine     │  │ Engine           │  │  Engine          │   │
│  │              │  │                  │  │                  │   │
│  │ 14 dimension │  │ 6 debt categories│  │ Rule-based +     │   │
│  │ scorers      │  │ analyzers        │  │ threshold-based  │   │
│  └──────┬───────┘  └────────┬─────────┘  └────────┬─────────┘   │
│         │                   │                     │              │
│         ▼                   ▼                     ▼              │
│  ┌──────────────────────────────────────────────────────────┐    │
│  │                    QualityService                         │    │
│  │  evaluate() / getLatest() / getHistory() / getReport()   │    │
│  └──────────────────────────────────────────────────────────┘    │
│         │                                                         │
│         ▼                                                         │
│  ┌──────────────────────────────────────────────────────────┐    │
│  │                  ReportGenerator                          │    │
│  │  JSON / YAML / Markdown / HTML                           │    │
│  └──────────────────────────────────────────────────────────┘    │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐    │
│  │                    QualityController                      │    │
│  │  REST endpoints: /api/projects/{id}/quality/*             │    │
│  └──────────────────────────────────────────────────────────┘    │
└──────────────────────────────────────────────────────────────────┘

    Inputs:                          Outputs:
    ┌──────────────────┐            ┌──────────────────────┐
    │ ValidationReport │            │ QualityEvaluationDto  │
    │ (from AVCE)      │──────────>│ - 14 dimension scores │
    └──────────────────┘            │ - Technical debt items │
    ┌──────────────────┐            │ - Recommendations     │
    │ ArchitectureModel│──────────>│ - Overall score       │
    │ (from IAME)      │            │ - Reports (4 formats) │
    └──────────────────┘            └──────────────────────┘
```

### Design Principles

1. **Deterministic Scoring** -- No AI or LLM calls in scoring calculations. All scores are reproducible from identical inputs.
2. **AI as Optional Explanation** -- AI is available only for generating human-readable explanations when `ai-explanations-enabled=true`.
3. **Historical Immutability** -- Evaluations are append-only. Previous evaluations are never overwritten.
4. **Evidence-Based** -- Every score includes structured evidence and references to source data.
5. **Configurable Weights** -- Dimension weights are externalized to configuration.

### Key Components

| Component | Responsibility |
|-----------|---------------|
| `ScoringEngine` | Interface for dimension scoring |
| `DefaultScoringEngine` | Deterministic implementation of 14 dimension scorers |
| `TechnicalDebtEngine` | Interface for debt estimation |
| `DefaultTechnicalDebtEngine` | Analyzes 6 debt categories from validation data |
| `QualityRecommendationEngine` | Rule-based recommendation generation |
| `ReportGenerator` | Multi-format report generation (JSON/YAML/MD/HTML) |
| `QualityService` | Orchestration: scoring, debt, recommendations, persistence |
| `QualityController` | REST API endpoints |
| `AqieMetrics` | Prometheus metrics collection |

### REST API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/projects/{id}/quality` | Trigger quality evaluation |
| `GET` | `/api/projects/{id}/quality` | Get latest evaluation |
| `GET` | `/api/projects/{id}/quality/history` | Get evaluation history |
| `GET` | `/api/projects/{id}/quality/report` | Generate quality report |
| `GET` | `/api/projects/{id}/quality/recommendations` | Get recommendations |
| `GET` | `/api/projects/{id}/quality/metrics` | Get aggregated metrics |

### Persistence

| Entity | Purpose |
|--------|---------|
| `QualityEvaluation` | Evaluation run record (status, scores, timestamps) |
| `QualityDimensionScore` | Per-dimension score with evidence and references |
| `QualityDebtItem` | Technical debt items with severity and effort |
| `QualityRecommendation` | Improvement recommendations |
| `QualityReport` | Generated reports in various formats |

## Alternatives Considered

### 1. Extend AVCE with Quality Scoring

**Rejected** -- AVCE focuses on validation rules and compliance. Adding quality dimensions would violate single responsibility. AQIE is a consumer of AVCE output, not an extension.

### 2. AI-Driven Quality Assessment

**Rejected for scoring** -- AI-based scoring introduces non-determinism, making regression tracking unreliable. However, AI is available as an optional explanation layer.

### 3. External Quality Tool Integration (SonarQube, etc.)

**Rejected** -- External tools operate on source code, not architecture models. AQIE evaluates architecture-level quality from model-level data, which is a different abstraction layer.

### 4. Real-Time Streaming Evaluation

**Rejected for initial implementation** -- Batch evaluation via REST API is simpler, sufficient for current needs, and avoids the complexity of event-driven quality monitoring.

## Consequences

### Positive

- **Quantifiable Quality Metrics** -- 14 dimensions provide comprehensive quality visibility
- **Technical Debt Tracking** -- 6 debt categories with severity, impact, and effort estimation
- **Actionable Recommendations** -- Rule-based engine generates prioritized improvement suggestions
- **Historical Trend Analysis** -- Append-only storage enables regression detection and quality tracking
- **Multi-Format Reporting** -- JSON, YAML, Markdown, and HTML for different stakeholders
- **Deterministic Reproducibility** -- Identical inputs always produce identical outputs
- **Configurable Weights** -- Teams can emphasize dimensions relevant to their context
- **Prometheus Metrics** -- Operational visibility into evaluation performance

### Negative

- **Additional Module Complexity** -- 5 new engine components, 5 repository interfaces, 6 entities
- **Scoring Calibration Required** -- Base scores and penalty coefficients need tuning against real-world architectures
- **Architecture Model Dependency** -- Scores depend on IAME producing well-structured models; poor models lead to misleading scores
- **No Real-Time Monitoring** -- Evaluations are triggered on-demand, not continuously

### Risks

- **Score Drift** -- If AVCE validation rules change, historical comparisons may be affected. Mitigation: validation report ID is stored with each evaluation.
- **Over-Reliance on Metrics** -- Quality scores may create false confidence. Mitigation: confidence values are included with every score, and evidence is always provided.

## Source References

| Component | File |
|-----------|------|
| QualityDimension enum | `src/main/java/com/autoarchai/aqie/entity/QualityDimension.java` |
| DefaultScoringEngine | `src/main/java/com/autoarchai/aqie/engine/DefaultScoringEngine.java` |
| DefaultTechnicalDebtEngine | `src/main/java/com/autoarchai/aqie/engine/DefaultTechnicalDebtEngine.java` |
| DefaultQualityRecommendationEngine | `src/main/java/com/autoarchai/aqie/engine/DefaultQualityRecommendationEngine.java` |
| DefaultReportGenerator | `src/main/java/com/autoarchai/aqie/engine/DefaultReportGenerator.java` |
| QualityService | `src/main/java/com/autoarchai/aqie/service/QualityService.java` |
| QualityController | `src/main/java/com/autoarchai/aqie/controller/QualityController.java` |
| QualityEngineProperties | `src/main/java/com/autoarchai/aqie/config/QualityEngineProperties.java` |
