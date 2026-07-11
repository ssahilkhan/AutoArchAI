# Architecture Smell Detection

## Overview

The Smell Detector identifies 12 types of architectural anti-patterns in the architecture model. It analyzes the element graph and relationship structure to find design problems that increase technical debt, reduce maintainability, or indicate structural issues.

## Architecture

```
SmellDetector (interface)
    └── DefaultSmellDetector
            └── ValidationKnowledgeBase (SmellRule entries)
```

## Smell Types (12)

| # | Smell Type | Default Severity | Description |
|---|-----------|-----------------|-------------|
| 1 | `GOD_COMPONENT` | ERROR | Component depends on > 50% of all other elements |
| 2 | `CIRCULAR_DEPENDENCY` | CRITICAL | Two or more components form a dependency cycle |
| 3 | `LAYER_VIOLATION` | ERROR | Component depends on a component in a higher layer |
| 4 | `ORPHAN_COMPONENT` | WARNING | Component has no incoming or outgoing relationships |
| 5 | `DUPLICATE_RESPONSIBILITY` | WARNING | Multiple components with near-identical names |
| 6 | `HIGH_COUPLING` | WARNING | Component has > 7 outgoing dependencies |
| 7 | `LOW_COHESION` | WARNING | Component interacts with > 3 different element types |
| 8 | `EXCESSIVE_DEPENDENCIES` | WARNING | Component has > 2x the average dependency count |
| 9 | `MISSING_INTERFACE` | INFO | Component has > 3 incoming deps but no interface |
| 10 | `MISSING_BOUNDARY` | INFO | Module has no BOUNDED_CONTEXT or SECURITY_BOUNDARY |
| 11 | `IMPROPER_DATABASE_ACCESS` | ERROR | Non-repository component directly accesses database |
| 12 | `SHARED_MUTABLE_STATE` | WARNING | Multiple non-repository components write to same database |

## Detection Algorithms

### 1. God Component

```
threshold = totalElements / 2
for each element:
    if outgoingDependencies > threshold:
        report GOD_COMPONENT smell
```

- **Threshold**: > 50% of all elements
- **Metric**: Count of unique outgoing dependency targets (DEPENDS_ON + CALLS)
- **Default Severity**: ERROR

### 2. Circular Dependency

Uses DFS-based cycle detection:

```
1. Build adjacency list from DEPENDS_ON and CALLS relationships
2. For each unvisited element:
    a. Start DFS with recursion stack tracking
    b. If a neighbor is in the recursion stack, cycle found
    c. Record all elements in the cycle
3. Report one CIRCULAR_DEPENDENCY smell per affected element
```

- **Algorithm**: Depth-First Search with recursion stack
- **Relationship types considered**: DEPENDS_ON, CALLS
- **Default Severity**: CRITICAL

### 3. Layer Violation

```
Layer mapping:
  REPOSITORY → inner layer (should not depend on outer)
  ENTITY → inner layer (should not depend on outer)

Violation rules:
  REPOSITORY → CONTROLLER: VIOLATION
  REPOSITORY → SERVICE: VIOLATION
  ENTITY → REPOSITORY: VIOLATION
  ENTITY → SERVICE: VIOLATION
```

- **Logic**: Checks source/target element type pairs for known layer violations
- **Relationship types considered**: DEPENDS_ON, CALLS
- **Default Severity**: ERROR

### 4. Orphan Component

```
allInvolvedIds = set of all source/target IDs from non-CONTAINS relationships
for each element:
    if element.id not in allInvolvedIds:
        report ORPHAN_COMPONENT smell
```

- **Logic**: Element has zero incoming and zero outgoing relationships (excluding CONTAINS)
- **Default Severity**: WARNING

### 5. Duplicate Responsibility

```
for each pair (a, b) of elements:
    distance = levenshteinDistance(a.name.toLowerCase(), b.name.toLowerCase())
    if 0 < distance < 3:
        report DUPLICATE_RESPONSIBILITY for both a and b
```

- **Algorithm**: Levenshtein edit distance between lowercase names
- **Threshold**: Distance between 1 and 2 (very similar names)
- **Deduplication**: Each element reported at most once via `alreadyReported` set
- **Default Severity**: WARNING

### 6. High Coupling

```
threshold = 7
for each element:
    if outgoingDependencies > threshold:
        report HIGH_COUPLING smell
```

- **Threshold**: > 7 outgoing DEPENDS_ON or CALLS relationships
- **Default Severity**: WARNING

### 7. Low Cohesion

```
threshold = 3
for each element:
    connectedTypes = set of ElementType values from all connected elements
    if connectedTypes.size() > threshold:
        report LOW_COHESION smell
```

- **Metric**: Diversity of `ElementType` values among all connected elements (both incoming and outgoing)
- **Threshold**: > 3 distinct types
- **Default Severity**: WARNING

### 8. Excessive Dependencies

```
average = sum(outgoingDeps per element) / elementCount
threshold = average * 2
for each element:
    if outgoingDependencies > threshold:
        report EXCESSIVE_DEPENDENCIES smell
```

- **Threshold**: > 2x the average dependency count
- **Default Severity**: WARNING

### 9. Missing Interface

```
threshold = 3
interfaceIds = set of INTERFACE element IDs
implementsTargets = set of target IDs from IMPLEMENTS relationships

for each element:
    incoming = count of incoming DEPENDS_ON/CALLS relationships
    hasInterface = element is INTERFACE OR element is target of IMPLEMENTS
    if incoming > threshold AND NOT hasInterface:
        report MISSING_INTERFACE smell
```

- **Threshold**: > 3 incoming dependencies without an associated interface
- **Default Severity**: INFO

### 10. Missing Boundary

```
moduleIds = set of MODULE element IDs
containedInModules = set of MODULE IDs that have CONTAINS relationships
modulesWithBoundary = set of MODULE IDs that contain BOUNDED_CONTEXT or SECURITY_BOUNDARY

for each MODULE element:
    if contained in a module AND has no boundary:
        report MISSING_BOUNDARY smell
```

- **Logic**: Module contains elements but has no BOUNDED_CONTEXT or SECURITY_BOUNDARY child
- **Default Severity**: INFO

### 11. Improper Database Access

```
databaseIds = set of DATABASE element IDs

for each READS_FROM or WRITES_TO relationship:
    if target is DATABASE AND source is NOT REPOSITORY:
        report IMPROPER_DATABASE_ACCESS smell
```

- **Logic**: Non-repository element directly reads from or writes to a database
- **Relationship types considered**: READS_FROM, WRITES_TO
- **Default Severity**: ERROR

### 12. Shared Mutable State

```
databaseIds = set of DATABASE element IDs
databaseWriters = map of DATABASE ID -> list of non-repository WRITES_TO source IDs

for each database with writers.size() > 1:
    for each writer:
        report SHARED_MUTABLE_STATE smell listing all co-writers
```

- **Logic**: Multiple non-repository components write to the same database
- **Default Severity**: WARNING

## Knowledge Base Rules

Each smell type has a corresponding `SmellRule` loaded by `ValidationKnowledgeBase`:

| Rule ID | Smell Type | Name |
|---------|-----------|------|
| SMELL-001 | GOD_COMPONENT | God Component |
| SMELL-002 | CIRCULAR_DEPENDENCY | Circular Dependency |
| SMELL-003 | LAYER_VIOLATION | Layer Violation |
| SMELL-004 | ORPHAN_COMPONENT | Orphan Component |
| SMELL-005 | DUPLICATE_RESPONSIBILITY | Duplicate Responsibility |
| SMELL-006 | HIGH_COUPLING | High Coupling |
| SMELL-007 | LOW_COHESION | Low Cohesion |
| SMELL-008 | EXCESSIVE_DEPENDENCIES | Excessive Dependencies |
| SMELL-009 | MISSING_INTERFACE | Missing Interface |
| SMELL-010 | MISSING_BOUNDARY | Missing Boundary |
| SMELL-011 | IMPROPER_DATABASE_ACCESS | Improper Database Access |
| SMELL-012 | SHARED_MUTABLE_STATE | Shared Mutable State |

Each rule provides: `ruleId`, `smellType`, `name`, `severity`, `description`, `detectionAlgorithm`, `recommendedFix`, `references`, `enabled`.

## Relationship Types Considered

| Category | Types |
|----------|-------|
| Dependency | `DEPENDS_ON`, `CALLS` |
| Data Access | `READS_FROM`, `WRITES_TO` |
| Containment | `CONTAINS` |
| Realization | `IMPLEMENTS` |
