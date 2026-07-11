# Architecture Refinement v7.1

## Overview

This document describes the architecture refinements performed on AutoArchAI v7.1.0 — a maintenance release focused on long-term maintainability without changing functionality.

## Refactoring Performed

### 1. Layering Violation Fixed (STEP 2)

**Before:** `DecisionController` directly injected `DecisionEngine` (engine layer), bypassing the service layer.

**After:** Created `DecisionService` as an intermediary. `DecisionController` → `DecisionService` → `DecisionEngine`.

**Files changed:**
- Created: `decision/service/DecisionService.java`
- Modified: `decision/controller/DecisionController.java`

### 2. Interface Standardization (STEP 3)

Added interfaces to all 5 major engines for replaceability and testability:

| Interface | Implementation | Package |
|-----------|---------------|---------|
| `DecisionEngine` | `DefaultDecisionEngine` | `decision.engine` |
| `ReasoningEngine` | `RequirementReasoningEngine` | `reasoning.engine` |
| `ArchitectureModelBuilder` | `ArchitectureBuilder` | `model.engine` |
| `ConsistencyValidator` | `ConsistencyEngine` | `model.engine` |
| `TechnologyRecommendationEngine` | `RecommendationEngine` | `itre.engine` |

**New interface files:**
- `decision/engine/DecisionEngine.java`
- `reasoning/engine/ReasoningEngine.java`
- `model/engine/ArchitectureModelBuilder.java`
- `model/engine/ConsistencyValidator.java`
- `itre/engine/TechnologyRecommendationEngine.java`

### 3. Module-Prefixed Bean Names (STEP 4)

All engines now have explicit module-prefixed bean names to prevent collisions:

| Bean Name | Class | Module |
|-----------|-------|--------|
| `esadeDecisionEngine` | `DefaultDecisionEngine` | ESADE |
| `esadeDecisionRuleEngine` | `RuleEngine` | ESADE |
| `esadeExplanationEngine` | `ExplanationEngine` | ESADE |
| `esadeConflictResolver` | `ConflictResolver` | ESADE |
| `esadeKnowledgeBase` | `KnowledgeBase` | ESADE |
| `hrreReasoningEngine` | `RequirementReasoningEngine` | HRRE |
| `iameArchitectureBuilder` | `ArchitectureBuilder` | IAME |
| `iameConsistencyValidator` | `ConsistencyEngine` | IAME |
| `iameQueryEngine` | `QueryEngine` | IAME |
| `itreRecommendationEngine` | `RecommendationEngine` | ITRE |
| `itreAlternativeEngine` | `AlternativeEngine` | ITRE |
| `itreCompatibilityEngine` | `CompatibilityEngine` | ITRE |
| `itreExplanationEngine` | `ExplanationEngine` | ITRE |
| `itreHistoryTracker` | `RecommendationHistoryTracker` | ITRE |
| `itreTechnologyRuleEngine` | `TechnologyRuleEngine` | ITRE |
| `itreKnowledgeBase` | `TechnologyKnowledgeBase` | ITRE |

### 4. @Value Field Injection Fixed (STEP 6)

Converted all `@Value` field injection to constructor injection:

| Class | Before | After |
|-------|--------|-------|
| `OpenAIProvider` | 3 `@Value` fields | Constructor parameters |
| `OllamaProvider` | 2 `@Value` fields | Constructor parameters |
| `RuleEngine` | 1 `@Value` field (non-final) | Constructor parameter (final) |
| `TechnologyRuleEngine` | 1 `@Value` field (non-final) | Constructor parameter (final) |

### 5. Configuration Properties Extracted (STEP 7)

Created `@ConfigurationProperties` classes for hardcoded values:

**`DecisionEngineProperties`** (`app.esade.*`):
- Priority thresholds (critical=90, high=70, medium=40)
- Confidence weights (aiReduction=0.5, knowledgeBonus=0.1)
- Conflict weights (engineeringRule=0.7, ai=0.3, conflictReduction=0.85)
- Base confidence per priority level (critical=0.95, high=0.85, medium=0.70, low=0.55)

**`TechnologyRecommendationProperties`** (`app.itre.*`):
- Confidence weights (ruleMatch=0.35, archConsistency=0.20, reqConfidence=0.15, decisionConfidence=0.20, aiAgreement=0.10)
- Priority thresholds (critical=90, high=75, medium=50)
- Consistency bonuses (base=0.5, microservices=0.3, messaging=0.3, caching=0.2)

### 6. Common Metrics Interface (STEP 8)

Created `ModuleMetrics` interface and `AbstractModuleMetrics` base class for standardized metrics:

- `ModuleMetrics` — interface with `getModuleName()`, `getExecutionTimeMs()`, `getProcessingCount()`, `getFailureCount()`, `getCacheHits()`, `getCacheMisses()`, `getAverageProcessingTimeMs()`, `toMap()`
- `AbstractModuleMetrics` — thread-safe implementation with `AtomicLong` counters
- Module-specific implementations: `EsadeMetrics`, `HrreMetrics`, `IameMetrics`, `ItreMetrics`

### 7. Structured Logging (STEP 9)

Created `ModuleLogging` utility for MDC-based structured logging:

- `MODULE_KEY`, `OPERATION_KEY`, `CORRELATION_KEY`, `VERSION_KEY`, `EXECUTION_TIME_KEY`
- `setModuleContext(module, operation)` — sets all MDC fields
- `generateCorrelationId()` — creates short correlation IDs
- `clearContext()` — cleans up MDC

### 8. Exception Hierarchy Standardized (STEP 10)

Created standardized exception hierarchy:

```
RuntimeException
└── ModuleException (abstract, has module field)
    ├── ValidationException (has code field)
    ├── ConfigurationException
    └── ProcessingException
```

All module-specific exceptions should extend `ModuleException` to carry module identification.

## Dependency Graph

```
Controller Layer
    ↓
Service Layer
    ↓
Engine Layer (implements Interface)
    ↓
Repository Layer
    ↓
Database

Modules:
  RIM (parser, service, entity, repository) — shared packages
  HRRE (reasoning engine, AI providers) — shared packages
  ESADE (decision engine, knowledge base) — dedicated package
  IAME (architecture model, graph, serialization) — dedicated package
  ITRE (technology recommendations) — dedicated package
```

## Interface Graph

```
DecisionController → DecisionService → DecisionEngine (interface) → DefaultDecisionEngine
ReasoningController → ReasoningService → ReasoningEngine (interface) → RequirementReasoningEngine
ArchitectureController → ArchitectureService → ArchitectureModelBuilder (interface) → ArchitectureBuilder
ArchitectureController → ArchitectureService → ConsistencyValidator (interface) → ConsistencyEngine
TechnologyRecommendationController → RecommendationService → TechnologyRecommendationEngine (interface) → RecommendationEngine
```

## Package Convention

Standard module package layout:
```
module/
├── controller/
├── service/
├── engine/
├── repository/
├── entity/
├── dto/
├── knowledge/
├── rules/
├── exception/
├── config/
├── metrics/
└── validation/
```

## Metrics Strategy

Every module exposes metrics via `ModuleMetrics` interface:
- Execution time (cumulative)
- Processing count
- Failure count
- Cache hits/misses
- Average processing time

Metrics feed into future Research Dashboard.

## Logging Strategy

Structured logging via MDC with fields:
- `module` — module identifier (ESADE, HRRE, IAME, ITRE)
- `operation` — current operation name
- `correlationId` — request correlation ID
- `version` — module version
- `executionTimeMs` — operation duration

## Caching Strategy

| Cache Name | Module | Purpose | TTL |
|------------|--------|---------|-----|
| `ruleEvaluations` | ESADE | Rule engine evaluation results | Indefinite (evicted on refresh) |
| `architectureModels` | IAME | Built architecture models | Indefinite |
| `technologyRuleEvaluations` | ITRE | Technology rule evaluation results | Indefinite (evicted on refresh) |
| `technologyRecommendations` | ITRE | Cached recommendations per project | Indefinite |

Rules: Deterministic computations are cached. Mutable state is never cached.
