# AQIE Quality Dimensions -- Detailed Documentation

## Overview

This document provides dimension-by-dimension documentation for all 14 quality dimensions evaluated by the AQIE scoring engine. For each dimension, we describe the data sources used, the scoring mechanics, and the evidence collected.

## Data Source Reference

| Source | Module | Description |
|--------|--------|-------------|
| AVCE Findings | `ValidationFindingDto` | Rule violations detected during validation |
| AVCE Smells | `ArchitectureSmellDto` | Architecture anti-patterns detected |
| AVCE Risks | `RiskAssessmentDto` | Risk assessments with scores |
| AVCE Compliance | `ComplianceScoreDto` | Principle-based compliance scores |
| AVCE Technology | `TechnologyCompatibilityDto` | Technology compatibility checks |
| AVCE Coverage | `RequirementCoverageDto` | Requirement coverage analysis |
| Arch Model | `ArchitectureModelDto` | Structural model from IAME |

---

## 1. MAINTAINABILITY

**Description**: Ability to modify, extend, and understand the architecture.

| Property | Value |
|----------|-------|
| Base Score | 50.0 |
| Base Confidence | 0.80 |
| Max Confidence | 1.00 |

### Data Sources

| Source | Field | Usage |
|--------|-------|-------|
| ValidationReport | `overallComplianceScore` | Starting score value |
| ValidationReport | `criticalCount` | Penalty: `criticalFindings * 5.0` |
| ValidationReport | `highCount` | Penalty: `highFindings * 2.0` |
| ValidationReport | `smells` | Penalty: `smellCount * 3.0` |
| ValidationReport | `complianceScores` | Blend with MAINTAINABILITY/SOLID principles |
| ArchModel | `elementCount` | Evidence only |
| ArchModel | `validationErrorCount` | Penalty: `errors * 2.0` |

### Scoring Formula

```
score = overallComplianceScore
score -= criticalCount * 5.0
score -= highCount * 2.0
score -= smellCount * 3.0
score = (score + matchingComplianceScore) / 2.0   // if MAINTAINABILITY compliance found
score -= validationErrorCount * 2.0                // from arch model
```

### Evidence Collected

- `Compliance score: {value}`
- `Critical findings: {count}`
- `Smells: {count}`
- `Element count: {count}`
- `Validation errors: {count}`

### Validation References

- `ComplianceScoreDto.principle` (contains MAINTAINABILITY or SOLID)

---

## 2. SCALABILITY

**Description**: Ability to handle increasing load and growth.

| Property | Value |
|----------|-------|
| Base Score | 50.0 |
| Base Confidence | 0.70 |
| Max Confidence | 0.90 |

### Data Sources

| Source | Field | Usage |
|--------|-------|-------|
| ValidationReport | `risks` | Count SCALABILITY risks: `count * 10.0` penalty |
| ValidationReport | `complianceScores` | Direct score replacement if SCALABILITY principle found |
| ValidationReport | `smells` | Penalty: `highCouplingSmells * 8.0` |
| ArchModel | `relationshipCount` | Evidence only |

### Scoring Formula

```
score = 50.0
score -= scalabilityRisks * 10.0
score = complianceScore                          // if SCALABILITY compliance found
score -= highCouplingSmells * 8.0
```

### Evidence Collected

- `Scalability risks: {count}`
- `Compliance {principle}: {score}`
- `High coupling smells: {count}`
- `Relationships: {count}`

### Validation References

- `RiskAssessment:SCALABILITY`
- `ComplianceScoreDto.principle` (SCALABILITY)

---

## 3. RELIABILITY

**Description**: Consistency and dependability of the architecture.

| Property | Value |
|----------|-------|
| Base Score | 60.0 |
| Base Confidence | 0.75 |
| Max Confidence | 0.95 |

### Data Sources

| Source | Field | Usage |
|--------|-------|-------|
| ValidationReport | `isValid` | Bonus: `+20.0` if valid; Penalty: `-15.0` if invalid |
| ValidationReport | `risks` | Count RELIABILITY risks: `count * 10.0` penalty |
| ValidationReport | `criticalCount` | Penalty: `criticalCount * 5.0` |
| ValidationReport | `complianceScores` | Evidence reference only |

### Scoring Formula

```
score = 60.0
if isValid:  score += 20.0
else:        score -= 15.0
score -= reliabilityRisks * 10.0
score -= criticalCount * 5.0
```

### Evidence Collected

- `Architecture is valid` / `Architecture is NOT valid`
- `Reliability risks: {count}`

### Validation References

- `RiskAssessment:RELIABILITY`
- `ComplianceScoreDto.principle` (RELIABILITY)

---

## 4. SECURITY

**Description**: Protection against threats and vulnerabilities.

| Property | Value |
|----------|-------|
| Base Score | 55.0 |
| Base Confidence | 0.70 |
| Max Confidence | 0.90 |

### Data Sources

| Source | Field | Usage |
|--------|-------|-------|
| ValidationReport | `findings` | Count SECURITY findings: `count * 8.0` penalty |
| ValidationReport | `risks` | Count SECURITY risks: `count * 12.0` penalty |
| ValidationReport | `complianceScores` | Blend with SECURITY compliance: `(score + cs) / 2` |
| ArchModel | `elements` | Bonus: `+5.0` for SECURITY_BOUNDARY elements |

### Scoring Formula

```
score = 55.0
score -= securityFindings * 8.0
score -= securityRisks * 12.0
score = (score + securityComplianceScore) / 2.0
score += 5.0 * securityBoundaryCount
```

### Evidence Collected

- `Security findings: {count}`
- `Security risks: {count}`
- `Compliance SECURITY: {score}`
- `Security boundaries defined: {count}`

### Validation References

- `ValidationFinding:SECURITY`
- `ComplianceScoreDto.principle` (SECURITY)

---

## 5. PERFORMANCE_READINESS

**Description**: Architecture suitability for performance requirements.

| Property | Value |
|----------|-------|
| Base Score | 50.0 |
| Base Confidence | 0.65 |
| Max Confidence | 0.85 |

### Data Sources

| Source | Field | Usage |
|--------|-------|-------|
| ValidationReport | `findings` | Count PERFORMANCE findings: `count * 6.0` penalty |
| ValidationReport | `risks` | Count PERFORMANCE risks: `count * 10.0` penalty |
| ValidationReport | `technologyChecks` | Penalty: `incompatibleTech * 5.0` |
| ValidationReport | `complianceScores` | Evidence reference only |

### Scoring Formula

```
score = 50.0
score -= perfFindings * 6.0
score -= perfRisks * 10.0
score -= incompatibleTech * 5.0
```

### Evidence Collected

- `Performance findings: {count}`
- `Performance risks: {count}`
- `Incompatible technologies: {count}`

### Validation References

- `TechnologyCompatibility:{count} incompatible`
- `ComplianceScoreDto.principle` (PERFORMANCE)

---

## 6. AVAILABILITY

**Description**: Uptime and fault tolerance capabilities.

| Property | Value |
|----------|-------|
| Base Score | 55.0 |
| Base Confidence | 0.60 |
| Max Confidence | 0.80 |

### Data Sources

| Source | Field | Usage |
|--------|-------|-------|
| ValidationReport | `risks` | Count AVAILABILITY risks: `count * 12.0` penalty |
| ValidationReport | `complianceScores` | Blend with AVAILABILITY compliance: `(score + cs) / 2` |
| ArchModel | `elements` | Bonus: `+5.0` for EVENT-type elements |

### Scoring Formula

```
score = 55.0
score -= availRisks * 12.0
score = (score + availComplianceScore) / 2.0
score += 5.0 * eventProducerCount
```

### Evidence Collected

- `Availability risks: {count}`
- `Event-driven components: {count}`

### Validation References

- `RiskAssessment:AVAILABILITY`
- `ComplianceScoreDto.principle` (AVAILABILITY)

---

## 7. MODULARITY

**Description**: Degree of component independence and encapsulation.

| Property | Value |
|----------|-------|
| Base Score | 50.0 |
| Base Confidence | 0.70 |
| Max Confidence | 0.90 |

### Data Sources

| Source | Field | Usage |
|--------|-------|-------|
| ArchModel | `elementCount`, `relationshipCount` | Ratio-based scoring |
| ArchModel | `elements` | Bonus for MODULE/SERVICE/COMPONENT types |
| ValidationReport | `smells` | Penalty: `orphanSmells * 8.0` |

### Scoring Formula

```
score = 50.0
ratio = relationshipCount / elementCount
if ratio < 2.0:  score += 15.0     // well-decomposed
if ratio > 4.0:  score -= 15.0     // overly coupled
score += 10.0 * decomposedElementCount  // MODULE + SERVICE + COMPONENT
score -= orphanSmells * 8.0
```

### Evidence Collected

- `Element/relationship ratio: {ratio}`
- `Decomposed elements (module/service/component): {count}`
- `Orphan smells: {count}`

### Validation References

- `SmellType:ORPHAN_COMPONENT`
- `Model: {modelName}`

---

## 8. COUPLING

**Description**: Degree of interdependency between components.

| Property | Value |
|----------|-------|
| Base Score | 60.0 |
| Base Confidence | 0.75 |
| Max Confidence | 0.95 |

### Data Sources

| Source | Field | Usage |
|--------|-------|-------|
| ValidationReport | `smells` | HIGH_COUPLING, CIRCULAR_DEPENDENCY: `count * 12.0` |
| ValidationReport | `smells` | GOD_COMPONENT: `count * 15.0` |
| ArchModel | `relationships`, `elements` | Average dependency analysis |

### Scoring Formula

```
score = 60.0
score -= couplingSmells * 12.0       // HIGH_COUPLING + CIRCULAR_DEPENDENCY
score -= godComponents * 15.0
avgDeps = relationships / elements
if avgDeps > 3.0:  score -= 15.0
if avgDeps < 1.5:  score += 10.0
```

### Evidence Collected

- `Coupling smells: {count}`
- `God components: {count}`
- `Avg dependencies per element: {ratio}`

### Validation References

- `SmellType:HIGH_COUPLING,CIRCULAR_DEPENDENCY`
- `SmellType:GOD_COMPONENT`

---

## 9. COHESION

**Description**: Degree of focus and responsibility within components.

| Property | Value |
|----------|-------|
| Base Score | 55.0 |
| Base Confidence | 0.70 |
| Max Confidence | 0.90 |

### Data Sources

| Source | Field | Usage |
|--------|-------|-------|
| ValidationReport | `smells` | LOW_COHESION: `count * 15.0` |
| ValidationReport | `smells` | DUPLICATE_RESPONSIBILITY: `count * 10.0` |
| ArchModel | `elements` | Bonus: `+10.0` for INTERFACE elements |

### Scoring Formula

```
score = 55.0
score -= lowCohesionSmells * 15.0
score -= duplicateSmells * 10.0
score += 10.0 * interfaceElementCount
```

### Evidence Collected

- `Low cohesion smells: {count}`
- `Duplicate responsibility smells: {count}`
- `Interfaces defined: {count}`

### Validation References

- `SmellType:LOW_COHESION`
- `SmellType:DUPLICATE_RESPONSIBILITY`

---

## 10. COMPLEXITY

**Description**: Structural and cognitive complexity of the architecture.

| Property | Value |
|----------|-------|
| Base Score | 60.0 |
| Base Confidence | 0.70 |
| Max Confidence | 0.90 |

### Data Sources

| Source | Field | Usage |
|--------|-------|-------|
| ValidationReport | `totalFindings` | Penalty: `min(findings * 1.5, 30.0)` |
| ValidationReport | `smells` | EXCESSIVE_DEPENDENCIES: `count * 10.0` |
| ValidationReport | `smells` | LAYER_VIOLATION: `count * 8.0` |
| ArchModel | `elementCount`, `relationshipCount` | Evidence only |

### Scoring Formula

```
score = 60.0
score -= min(totalFindings * 1.5, 30.0)    // capped at 30
score -= excessiveDepSmells * 10.0
score -= layerViolations * 8.0
```

### Evidence Collected

- `Total findings: {count}`
- `Excessive dependency smells: {count}`
- `Layer violations: {count}`
- `Elements: {count}; Relationships: {count}`

### Validation References

- `SmellType:EXCESSIVE_DEPENDENCIES`
- `SmellType:LAYER_VIOLATION`

---

## 11. TECHNICAL_DEBT

**Description**: Accumulated cost of shortcuts and suboptimal decisions.

| Property | Value |
|----------|-------|
| Base Score | 65.0 |
| Base Confidence | 0.85 (hardcoded, no AM dependency) |

### Data Sources

| Source | Field | Usage |
|--------|-------|-------|
| ValidationReport | `criticalCount` | Penalty: `count * 8.0` |
| ValidationReport | `highCount` | Penalty: `count * 4.0` |
| ValidationReport | `mediumCount` | Penalty: `count * 1.5` |
| ValidationReport | `smells` | Penalty: `count * 2.0` |
| ValidationReport | `risks` | Penalty: `count * 3.0` |

### Scoring Formula

```
score = 65.0
score -= criticalCount * 8.0
score -= highCount * 4.0
score -= mediumCount * 1.5
score -= smellCount * 2.0
score -= riskCount * 3.0
```

### Evidence Collected

- `Critical: {count}; High: {count}; Medium: {count}`
- `Smells: {count}`
- `Risks: {count}`

### Validation References

- `ArchitectureSmells:{count};`
- `RiskAssessments:{count}`

---

## 12. DEPLOYMENT_READINESS

**Description**: Suitability for deployment and operations.

| Property | Value |
|----------|-------|
| Base Score | 50.0 |
| Base Confidence | 0.70 |
| Max Confidence | 0.80 |

### Data Sources

| Source | Field | Usage |
|--------|-------|-------|
| ValidationReport | `isValid` | Bonus: `+20.0` if valid |
| ValidationReport | `overallComplianceScore` | Adjustment: `(compliance - 50) * 0.3` |
| ValidationReport | `technologyChecks` | Penalty: `techIssues * 8.0` |
| ValidationReport | `coverage` | Penalty: `coverageGaps * 3.0` |

### Scoring Formula

```
score = 50.0
if isValid: score += 20.0
score += (complianceScore - 50.0) * 0.3
score -= techIssues * 8.0
score -= coverageGaps * 3.0
```

### Evidence Collected

- `Architecture valid`
- `Compliance: {score}`
- `Technology issues: {count}`
- `Coverage gaps: {count}`

### Validation References

- `TechnologyCompatibility`

---

## 13. EXTENSIBILITY

**Description**: Ease of adding new features and capabilities.

| Property | Value |
|----------|-------|
| Base Score | 50.0 |
| Base Confidence | 0.65 |
| Max Confidence | 0.85 |

### Data Sources

| Source | Field | Usage |
|--------|-------|-------|
| ArchModel | `elements` | Bonus: INTERFACE `*3`, BOUNDED_CONTEXT `*5`, AGGREGATE `*4` |
| ValidationReport | `smells` | MISSING_BOUNDARY: `count * 10.0` penalty |
| ValidationReport | `smells` | MISSING_INTERFACE: `count * 8.0` penalty |

### Scoring Formula

```
score = 50.0
score += interfaceCount * 3.0
score += boundedContextCount * 5.0
score += aggregateCount * 4.0
score -= missingBoundarySmells * 10.0
score -= missingInterfaceSmells * 8.0
```

### Evidence Collected

- `Interfaces: {count}; Bounded contexts: {count}; Aggregates: {count}`
- `Missing boundaries: {count}`
- `Missing interfaces: {count}`

### Validation References

- `SmellType:MISSING_BOUNDARY`
- `SmellType:MISSING_INTERFACE`

---

## 14. TESTABILITY

**Description**: Ease of testing the architecture effectively.

| Property | Value |
|----------|-------|
| Base Score | 45.0 |
| Base Confidence | 0.65 |
| Max Confidence | 0.85 |

### Data Sources

| Source | Field | Usage |
|--------|-------|-------|
| ArchModel | `elements` | Bonus: INTERFACE `*4` (testable seams) |
| ValidationReport | `smells` | GOD_COMPONENT: `count * 12.0` penalty |
| ValidationReport | `smells` | CIRCULAR_DEPENDENCY: `count * 10.0` penalty |
| ValidationReport | `totalFindings` | Penalty: `min(findings * 0.5, 15.0)` |

### Scoring Formula

```
score = 45.0
score += interfaceCount * 4.0
score -= godComponents * 12.0
score -= circularDeps * 10.0
score -= min(totalFindings * 0.5, 15.0)
```

### Evidence Collected

- `Interfaces (testable seams): {count}`
- `God components (hard to test): {count}`
- `Circular dependencies: {count}`
- `Total findings impact: {count}`

### Validation References

- `SmellType:GOD_COMPONENT`
- `SmellType:CIRCULAR_DEPENDENCY`

---

## Dimension Cross-Reference Matrix

This matrix shows which AVCE data sources are consumed by each dimension:

| Dimension | Findings | Smells | Risks | Compliance | Tech Checks | Coverage | Arch Model |
|-----------|----------|--------|-------|------------|-------------|----------|------------|
| MAINTAINABILITY | - | - | - | Blend | - | - | Errors |
| SCALABILITY | - | - | Score | Replace | - | - | - |
| RELIABILITY | - | - | Score | - | - | - | - |
| SECURITY | Score | - | Score | Blend | - | - | Bonus |
| PERFORMANCE_READINESS | Score | - | Score | Ref | Score | - | - |
| AVAILABILITY | - | - | Score | Blend | - | - | Bonus |
| MODULARITY | - | Score | - | - | - | - | Ratio |
| COUPLING | - | Score | - | - | - | - | AvgDeps |
| COHESION | - | Score | - | - | - | - | Bonus |
| COMPLEXITY | Score | Score | - | - | - | - | Counts |
| TECHNICAL_DEBT | Counts | Score | Score | - | - | - | - |
| DEPLOYMENT_READINESS | - | - | - | Adjust | Score | Score | - |
| EXTENSIBILITY | - | Score | - | - | - | - | Bonus |
| TESTABILITY | Score | Score | - | - | - | - | Bonus |

**Key**: Score = penalty/bonus based on count; Blend = `(score + compliance) / 2`; Replace = directly use compliance score; Adjust = delta from compliance; Ref = evidence reference only; Bonus = additive score; Counts = penalty from counts
