# AQIE Technical Debt Engine

## Overview

The `DefaultTechnicalDebtEngine` implements the `TechnicalDebtEngine` interface and analyzes AVCE validation report data to identify, categorize, and estimate technical debt items. Each debt item includes severity, impact, effort estimation, and actionable recommendations.

## Architecture

```
┌──────────────────────────────────────────────────────────────┐
│               DefaultTechnicalDebtEngine                      │
│                                                              │
│  Input: ValidationReportDto (from AVCE)                      │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐    │
│  │              6 Debt Analyzers                         │    │
│  │                                                      │    │
│  │  ┌──────────────┐  ┌──────────────┐                 │    │
│  │  │ Architecture │  │     Code     │                 │    │
│  │  │    Debt      │  │    Debt      │                 │    │
│  │  └──────┬───────┘  └──────┬───────┘                 │    │
│  │         │                  │                          │    │
│  │  ┌──────┴───────┐  ┌──────┴───────┐                 │    │
│  │  │ Technology   │  │   Security   │                 │    │
│  │  │    Debt      │  │    Debt      │                 │    │
│  │  └──────┬───────┘  └──────┬───────┘                 │    │
│  │         │                  │                          │    │
│  │  ┌──────┴───────┐  ┌──────┴───────┐                 │    │
│  │  │ Performance  │  │Maintainabi-  │                 │    │
│  │  │    Debt      │  │   lity Debt  │                 │    │
│  │  └──────────────┘  └──────────────┘                 │    │
│  └──────────────────────────────────────────────────────┘    │
│                                                              │
│  Output: List<TechnicalDebtItemDto>                          │
└──────────────────────────────────────────────────────────────┘
```

## Debt Categories

| Category | Description | Data Sources |
|----------|-------------|-------------|
| `ARCHITECTURE` | Structural design issues | AVCE smells + architecture-related risks |
| `CODE` | Code quality issues (god components, duplicates, low cohesion) | Specific smell types: GOD_COMPONENT, DUPLICATE_RESPONSIBILITY, LOW_COHESION |
| `TECHNOLOGY` | Technology stack incompatibilities | AVCE technology compatibility checks |
| `SECURITY` | Security vulnerabilities and risks | Security findings + security risk assessments |
| `PERFORMANCE` | Performance risks and findings | Performance risk assessments + performance findings |
| `MAINTAINABILITY` | Low compliance scores | Compliance scores below threshold (60.0) |

## Severity Mapping

### From AVCE Finding Severity

```java
private DebtSeverity mapSmellSeverity(FindingSeverity avceSeverity) {
    return switch (avceSeverity) {
        case CRITICAL -> DebtSeverity.CRITICAL;
        case HIGH     -> DebtSeverity.HIGH;
        case MEDIUM   -> DebtSeverity.MEDIUM;
        case LOW, INFO -> DebtSeverity.LOW;
    };
}
```

| AVCE FindingSeverity | DebtSeverity |
|---------------------|--------------|
| CRITICAL | CRITICAL |
| HIGH | HIGH |
| MEDIUM | MEDIUM |
| LOW | LOW |
| INFO | LOW |

### From Risk Score

```java
private DebtSeverity riskScoreToSeverity(Double riskScore) {
    if (riskScore == null) return DebtSeverity.MEDIUM;
    if (riskScore >= 8.0) return DebtSeverity.CRITICAL;
    if (riskScore >= 6.0) return DebtSeverity.HIGH;
    if (riskScore >= 4.0) return DebtSeverity.MEDIUM;
    return DebtSeverity.LOW;
}
```

| Risk Score Range | DebtSeverity |
|-----------------|--------------|
| 8.0 - 10.0 | CRITICAL |
| 6.0 - 7.9 | HIGH |
| 4.0 - 5.9 | MEDIUM |
| 0.0 - 3.9 | LOW |

### From Compliance Score

```java
// In analyzeMaintainabilityDebt():
DebtSeverity severity = cs.score() < 30.0 ? DebtSeverity.HIGH : DebtSeverity.MEDIUM;
```

Only compliance scores below 60.0 generate debt items.

## Impact Estimation

Impact is derived from severity using a deterministic mapping:

```java
private double severityToImpact(DebtSeverity severity) {
    return switch (severity) {
        case CRITICAL -> 9.0;
        case HIGH     -> 7.0;
        case MEDIUM   -> 5.0;
        case LOW      -> 2.0;
    };
}
```

For maintainability debt from compliance scores, impact is calculated:

```java
double impact = 10.0 - (cs.score() / 10.0);
```

| Compliance Score | Calculated Impact |
|-----------------|-------------------|
| 0 | 10.0 |
| 30 | 7.0 |
| 50 | 5.0 |
| 59 | 4.1 |

## Effort Estimation

Effort is estimated using configurable base values from `QualityEngineProperties.DebtEstimation`:

```java
private double estimateEffort(DebtSeverity severity) {
    QualityEngineProperties.DebtEstimation est = properties.getDebtEstimation();
    return switch (severity) {
        case CRITICAL -> est.getBaseEffortHoursCritical();  // 40.0
        case HIGH     -> est.getBaseEffortHoursHigh();      // 20.0
        case MEDIUM   -> est.getBaseEffortHoursMedium();    // 8.0
        case LOW      -> est.getBaseEffortHoursLow();       // 2.0
    };
}
```

| Severity | Default Effort (hours) |
|----------|----------------------|
| CRITICAL | 40.0 |
| HIGH | 20.0 |
| MEDIUM | 8.0 |
| LOW | 2.0 |

Technology debt items have fixed effort: **20.0 hours** (regardless of severity, since they're always HIGH).

### Configuration

```yaml
app:
  aqie:
    debt-estimation:
      critical-impact-threshold: 8.0
      high-impact-threshold: 6.0
      medium-impact-threshold: 4.0
      base-effort-hours-critical: 40.0
      base-effort-hours-high: 20.0
      base-effort-hours-medium: 8.0
      base-effort-hours-low: 2.0
```

## Priority Assignment

Priority is mapped directly from severity:

```java
private RecommendationPriority severityToPriority(DebtSeverity severity) {
    return switch (severity) {
        case CRITICAL -> RecommendationPriority.CRITICAL;
        case HIGH     -> RecommendationPriority.HIGH;
        case MEDIUM   -> RecommendationPriority.MEDIUM;
        case LOW      -> RecommendationPriority.LOW;
    };
}
```

## Analysis Methods

### Architecture Debt

Processes two AVCE sources:

1. **All architecture smells** -- each smell becomes a debt item categorized as `ARCHITECTURE`
2. **MAINTAINABILITY/RELIABILITY risks** -- risk assessments in these categories generate architecture debt items

### Code Debt

Filters smells for code-quality patterns:

```
GOD_COMPONENT, DUPLICATE_RESPONSIBILITY, LOW_COHESION
```

These are categorized as `CODE` debt.

### Technology Debt

Processes `TechnologyCompatibilityDto` entries where `isCompatible != true`:

```
Title: "Technology incompatibility: {technologyA} + {technologyB}"
Severity: Always HIGH
Impact: 7.0
Effort: 20.0 hours
```

### Security Debt

Combines two sources:
1. **Findings with SECURITY category** -- mapped from finding severity
2. **Risks with SECURITY category** -- mapped from risk score

### Performance Debt

Combines two sources:
1. **Risks with PERFORMANCE category** -- mapped from risk score
2. **Findings with PERFORMANCE category** -- mapped from finding severity

### Maintainability Debt

Processes compliance scores below 60.0:

```
Score < 30.0  -> HIGH severity
Score >= 30.0 -> MEDIUM severity
```

## Debt Item Structure

```java
TechnicalDebtItemDto
├── debtCategory: DebtCategory
├── title: String
├── description: String
├── severity: DebtSeverity
├── impact: double (0-10)
├── estimatedEffortHours: double
├── priority: RecommendationPriority
├── affectedComponents: List<String>
├── evidence: String
└── recommendation: String
```

## Deterministic Guarantee

The technical debt engine is **100% deterministic**. Given identical AVCE validation report data, it always produces the same debt items with identical categorization, severity, impact, and effort estimates.
