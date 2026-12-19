# Requirement Coverage Analysis

## Overview

The Coverage Analyzer tracks whether every requirement is traceable to architecture elements, decisions, or technology recommendations. It identifies coverage gaps -- requirements that are not addressed by any architecture artifact.

## Architecture

```
CoverageAnalyzer (interface)
    └── DefaultCoverageAnalyzer (no external dependencies)
```

## Coverage Sources

Three independent sources are checked for each requirement:

| # | Source | Field Searched | Description |
|---|--------|---------------|-------------|
| 1 | Architecture Elements | `sourceRequirementId` | Comma-separated requirement IDs on each element |
| 2 | Architecture Decisions | `supportingRequirements` | Comma-separated requirement IDs on each decision |
| 3 | Technology Recommendations | `supportingRequirementIds` | Comma-separated requirement IDs on each recommendation |

## Input

| Parameter | Type | Source |
|-----------|------|--------|
| `elements` | `List<ArchitectureElement>` | From IAME (architecture_elements table) |
| `relationships` | `List<ArchitectureRelationship>` | From IAME (architecture_relationships table) |
| `decisions` | `List<ArchitectureDecision>` | From ESADE (architecture_decisions table) |
| `recommendations` | `List<TechnologyRecommendation>` | From ITRE (technology_recommendations table) |
| `requirementIds` | `List<String>` | Extracted from elements and decisions by `DefaultValidationEngine.extractRequirementIds()` |

## Output

`List<RequirementCoverageDto>` with one entry per requirement:

| Field | Type | Description |
|-------|------|-------------|
| `requirementId` | `String` | The requirement identifier (e.g. FR-001) |
| `requirementTitle` | `String` | The requirement title (set to requirementId) |
| `isCovered` | `boolean` | `true` if covered by at least one source |
| `coveredByDecisions` | `List<String>` | Decision names that reference this requirement |
| `coveredByElements` | `List<String>` | Element names whose `sourceRequirementId` includes this requirement |
| `coveredByTechnologies` | `List<String>` | Technology names whose `supportingRequirementIds` includes this requirement |
| `coverageGaps` | `List<String>` | Descriptions of what's missing |

## Coverage Score Calculation

```
coveredCount = count of requirements where isCovered == true
totalRequirements = total number of unique requirement IDs
coverageScore = (coveredCount / totalRequirements) * 100
```

If no requirements exist, `coverageScore` defaults to 100.0.

## Gap Identification

For each uncovered requirement, the following gaps may be reported:

| Gap | Meaning |
|-----|---------|
| `"No architecture element covers this requirement"` | No element's `sourceRequirementId` includes this requirement |
| `"No architecture decision covers this requirement"` | No decision's `supportingRequirements` includes this requirement |
| `"No technology recommendation covers this requirement"` | No recommendation's `supportingRequirementIds` includes this requirement |

## Requirement ID Extraction

The `DefaultValidationEngine.extractRequirementIds()` method collects unique requirement IDs from:

1. **Elements**: Each `ArchitectureElement.sourceRequirementId` is split by comma and trimmed
2. **Decisions**: Each `ArchitectureDecision.supportingRequirements` is split by comma and trimmed

Results are collected in a `TreeSet` for natural sorting and deduplication.

## Coverage Determination

A requirement is considered **covered** if at least one of these is true:

```
coveredByElements is not empty
    OR coveredByDecisions is not empty
    OR coveredByTechnologies is not empty
```

## Comma-Separated Parsing

All three sources use the same parsing logic:

```
parseCommaSeparated(str):
    if str is null or blank: return empty list
    split by ","
    trim each element
    filter out empty strings
    return list
```
