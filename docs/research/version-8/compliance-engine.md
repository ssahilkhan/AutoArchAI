# Compliance Engine

## Overview

The Compliance Engine evaluates architecture models against 10 software engineering principles. It produces per-principle scores and detailed violation reports. All evaluation is deterministic -- no AI dependency.

## Principles Evaluated

| # | Principle | Enum Value | Description |
|---|-----------|------------|-------------|
| 1 | Single Responsibility | `SINGLE_RESPONSIBILITY` | Each component should have one reason to change |
| 2 | Open/Closed | `OPEN_CLOSED` | Software entities should be open for extension, closed for modification |
| 3 | Dependency Inversion | `DEPENDENCY_INVERSION` | High-level modules should depend on abstractions, not low-level modules |
| 4 | Interface Segregation | `INTERFACE_SEGREGATION` | Clients should not be forced to depend on interfaces they do not use |
| 5 | Liskov Substitution | `LISKOV_SUBSTITUTION` | Subtypes must be substitutable for their base types |
| 6 | Clean Architecture | `CLEAN_ARCHITECTURE` | Architecture must have clear layers: entities, use cases, adapters, frameworks |
| 7 | DRY | `DRY` | Every piece of knowledge must have a single, unambiguous representation |
| 8 | KISS | `KISS` | Keep it simple, stupid -- avoid unnecessary complexity |
| 9 | Separation of Concerns | `SEPARATION_OF_CONCERNS` | Each component should address a separate concern |
| 10 | SOLID (aggregate) | `SOLID` | Overall compliance with all five SOLID principles |

## Architecture

```
ComplianceEngine (interface)
    └── DefaultComplianceEngine
            └── ValidationKnowledgeBase (ComplianceRule entries)
```

## Scoring Methodology

For each principle:

```
score = (passedRules / totalRules) * 100
```

Where:
- `totalRules` = built-in heuristic rules + YAML-defined `ComplianceRule` entries for that principle
- `passedRules` = count of rules that produced zero violations
- `failedRules` = `totalRules - passedRules`
- `maxScore` = 100.0

If `totalRules == 0`, the score defaults to 100.0 (all checks passed).

## Detection Algorithms

### Single Responsibility Principle (SRP)

- Counts elements by `ElementType`
- If any single type constitutes > 40% of total elements, it fails
- Rationale: disproportionate concentration of one type suggests multiple responsibilities are bundled

### Open/Closed Principle (OCP)

- Checks that `IMPLEMENTS` relationships exist (extension via abstraction)
- If no IMPLEMENTS relationships and elements exist, it fails
- Checks for same-type DEPENDS_ON relationships (indicating modification rather than extension)
- Excludes DATABASE and EXTERNAL_SYSTEM types from same-type check

### Dependency Inversion Principle (DIP)

- High-level types: `SERVICE`, `CONTROLLER`
- Low-level types: `REPOSITORY`, `DATABASE`
- Fails if any high-level type has a `DEPENDS_ON` or `CALLS` relationship directly to a low-level type

### Interface Segregation Principle (ISP)

- Counts incoming `DEPENDS_ON` relationships per element
- If an element has > 2 incoming dependencies and is not itself an INTERFACE and has no IMPLEMENTS relationship targeting it, it fails
- Rationale: widely-depended-upon components should define explicit contracts

### Liskov Substitution Principle (LSP)

- Checks all `IMPLEMENTS` relationships
- Fails if any element implements itself (circular implementation)
- Validates that source and target of IMPLEMENTS are distinct elements

### DRY

- Groups elements by lowercase name
- Fails if any name appears more than once (duplicate element names)

### KISS

- Counts outgoing `DEPENDS_ON` and `CALLS` relationships per element
- Fails if any element has > 7 outgoing dependencies
- Rationale: excessive dependencies indicate unnecessary complexity

### Separation of Concerns

- For each element, collects the set of `ElementType`s it connects to via `DEPENDS_ON` or `CALLS`
- Fails if an element connects to > 5 different element types
- Rationale: broad type diversity indicates mixed concerns

### Clean Architecture

- Defines four layers:
  - **Entities**: ENTITY, VALUE_OBJECT, AGGREGATE
  - **Use Cases**: SERVICE, COMPONENT
  - **Adapters**: CONTROLLER, REPOSITORY, API
  - **Frameworks**: DATABASE, EXTERNAL_SYSTEM, MESSAGE_QUEUE, CACHE
- Fails if any layer has zero elements
- Reports all missing layers

### SOLID (Aggregate)

- Runs SRP, OCP, DIP, ISP, and LSP evaluations
- `passed` = count of individual principles with zero violations (out of 5)
- `total` = 5
- Score = `(passed / 5) * 100`

## YAML-Loaded Rules

Additional rules loaded from `ValidationKnowledgeBase` supplement the built-in heuristics. Each `ComplianceRule` entry has:

| Field | Type | Description |
|-------|------|-------------|
| `ruleId` | `String` | Unique identifier (e.g. COMP-001) |
| `name` | `String` | Human-readable name |
| `principle` | `CompliancePrinciple` | Target principle |
| `description` | `String` | What the rule checks |
| `detectionAlgorithm` | `String` | How violations are detected |
| `recommendedFix` | `String` | How to fix violations |
| `references` | `List<String>` | Literature references |
| `enabled` | `boolean` | Whether the rule is active |

## Default Compliance Rules

| Rule ID | Name | Principle |
|---------|------|-----------|
| COMP-001 | Single Responsibility Principle | SINGLE_RESPONSIBILITY |
| COMP-002 | Open/Closed Principle | OPEN_CLOSED |
| COMP-003 | Dependency Inversion Principle | DEPENDENCY_INVERSION |
| COMP-004 | Interface Segregation Principle | INTERFACE_SEGREGATION |
| COMP-005 | Liskov Substitution Principle | LISKOV_SUBSTITUTION |
| COMP-006 | DRY Principle | DRY |
| COMP-007 | KISS Principle | KISS |
| COMP-008 | Separation of Concerns | SEPARATION_OF_CONCERNS |
| COMP-009 | Clean Architecture Layers | CLEAN_ARCHITECTURE |
| COMP-010 | SOLID Overall Score | SOLID |

## Score Aggregation

The `DefaultComplianceEngine.evaluateCompliance()` method:

1. Iterates over all `CompliancePrinciple` enum values
2. For each principle, calls `evaluatePrinciple()` which:
   - Runs the built-in detection algorithm (switch on principle)
   - Loads YAML rules for that principle from `ValidationKnowledgeBase`
   - Counts passed/total rules
   - Computes `score = (passedRules / totalRules) * 100`
3. Returns `List<ComplianceScoreDto>` with one entry per principle

The `DefaultValidationEngine` then computes `overallComplianceScore` as the arithmetic mean of all principle scores.
