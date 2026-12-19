# AQIE Quality Recommendation Engine

## Overview

The `DefaultQualityRecommendationEngine` implements the `QualityRecommendationEngine` interface and generates prioritized, actionable quality improvement recommendations based on dimension scores and technical debt items. The engine uses a **rule-based approach** with four distinct recommendation generators.

## Architecture

```
┌──────────────────────────────────────────────────────────────────┐
│              DefaultQualityRecommendationEngine                   │
│                                                                  │
│  Input:                                                          │
│  ┌──────────────────────────┐  ┌──────────────────────────────┐  │
│  │ List<QualityDimension    │  │ List<TechnicalDebtItemDto>   │  │
│  │ ScoreDto>                │  │                              │  │
│  └────────────┬─────────────┘  └──────────────┬───────────────┘  │
│               │                               │                  │
│               ▼                               ▼                  │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │              4 Recommendation Generators                  │   │
│  │                                                          │   │
│  │  1. Dimension Recommendations (low scores)               │   │
│  │  2. Debt Recommendations (critical/high/security debt)   │   │
│  │  3. Coupling Recommendations (poor coupling+cohesion)    │   │
│  │  4. Testability Recommendations (low testability)        │   │
│  └──────────────────────────────────────────────────────────┘   │
│                           │                                      │
│                           ▼                                      │
│  Output: List<QualityRecommendationDto>                          │
└──────────────────────────────────────────────────────────────────┘
```

## Thresholds

| Constant | Value | Purpose |
|----------|-------|---------|
| `LOW_SCORE_THRESHOLD` | 40.0 | Dimensions below this trigger CRITICAL recommendations |
| `MEDIUM_SCORE_THRESHOLD` | 60.0 | Dimensions below this trigger HIGH recommendations |
| `HIGH_IMPROVEMENT_THRESHOLD` | 10.0 | Used for expected improvement capping |

## Recommendation Generators

### 1. Dimension Recommendations

Evaluates each quality dimension score and generates recommendations for underperforming dimensions.

**Logic:**

| Score Range | Priority | Expected Improvement | Title Pattern |
|-------------|----------|---------------------|---------------|
| < 40.0 | CRITICAL | `min(100 - score, 30.0)` | "Improve {dimension}" |
| 40.0 - 59.9 | HIGH | `min(60 - score, 15.0)` | "Enhance {dimension}" |
| >= 60.0 | (none) | N/A | No recommendation |

**Example output for SECURITY score of 35.0:**

```json
{
  "title": "Improve Security",
  "description": "The Security score is critically low at 35.0/100. Significant improvement is needed.",
  "reason": "Score below 40.0 threshold indicates major quality concerns in this dimension.",
  "expectedImprovement": 30.0,
  "affectedDimensions": ["SECURITY"],
  "priority": "CRITICAL",
  "supportingEvidence": "Security findings: 5; Security risks: 3"
}
```

### 2. Debt Recommendations

Analyzes technical debt items for critical, high, and security-related debt.

**Three recommendation types:**

#### Critical Debt

| Condition | Priority | Expected Improvement |
|-----------|----------|---------------------|
| `count(CRITICAL debt) > 0` | CRITICAL | `criticalDebt * 5.0` |

Includes total estimated effort in hours.

#### High Debt

| Condition | Priority | Expected Improvement |
|-----------|----------|---------------------|
| `count(HIGH debt) > 0` | HIGH | `highDebt * 3.0` |

#### Security Debt

| Condition | Priority | Expected Improvement |
|-----------|----------|---------------------|
| `count(SECURITY category) > 0` | CRITICAL | `securityDebt * 4.0` |

All three types are independent -- a single evaluation can produce all three debt recommendations.

### 3. Coupling Recommendations

Detects when both coupling and cohesion dimensions are below average.

| Condition | Priority | Expected Improvement |
|-----------|----------|---------------------|
| `coupling < 60.0 AND cohesion < 60.0` | HIGH | 15.0% |

**Affected Dimensions**: COUPLING, COHESION, MODULARITY

This cross-dimensional recommendation addresses structural quality holistically.

### 4. Testability Recommendations

Detects critically low testability scores.

| Condition | Priority | Expected Improvement |
|-----------|----------|---------------------|
| `testability < 40.0` | HIGH | 20.0% |

**Affected Dimensions**: TESTABILITY, MODULARITY

## Recommendation Structure

```java
QualityRecommendationDto
├── title: String                    (actionable title)
├── description: String              (detailed description)
├── reason: String                   (why this recommendation matters)
├── expectedImprovement: double      (estimated % improvement)
├── affectedDimensions: List<QualityDimension>  (which dimensions improve)
├── priority: RecommendationPriority (CRITICAL, HIGH, MEDIUM, LOW)
├── supportingEvidence: String       (evidence from scoring/debt analysis)
└── affectedComponents: List<String> (optional, specific components)
```

## Priority Assignment

All recommendations use explicit priority levels from the generators:

| Generator | Condition | Priority |
|-----------|-----------|----------|
| Dimension | Score < 40 | CRITICAL |
| Dimension | Score < 60 | HIGH |
| Debt | Critical debt exists | CRITICAL |
| Debt | High debt exists | HIGH |
| Debt | Security debt exists | CRITICAL |
| Coupling | Both < 60 | HIGH |
| Testability | Score < 40 | HIGH |

## Deterministic Guarantee

The recommendation engine is **100% deterministic**. Given identical dimension scores and debt items:

1. No AI or LLM calls are made
2. No randomization is used
3. No external service calls occur
4. All thresholds are compile-time constants
5. Output order is deterministic (same iteration order)

## Edge Cases

| Scenario | Behavior |
|----------|----------|
| Empty dimension scores | No dimension recommendations |
| Empty debt items | No debt recommendations |
| Null score value | Skipped (null check on `rawScore()`) |
| Null dimension | Skipped (null check on `dimension()`) |
| Null debt severity | Skipped in count filters |
| Null debt category | Skipped in security filter |
| Null estimated effort | Defaults to 0.0 in summation |

## Expected Improvement Calculation

Expected improvement represents the estimated percentage increase in overall quality if the recommendation is addressed:

| Generator | Formula | Cap |
|-----------|---------|-----|
| Low dimension | `min(100 - score, 30.0)` | 30% |
| Medium dimension | `min(60 - score, 15.0)` | 15% |
| Critical debt | `count * 5.0` | None |
| High debt | `count * 3.0` | None |
| Security debt | `count * 4.0` | None |
| Coupling | Fixed 15.0 | 15% |
| Testability | Fixed 20.0 | 20% |
