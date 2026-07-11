# End-to-End Traceability

## Overview
Traceability in AVCE v8 connects validation findings back to the originating requirements, architecture decisions, affected elements, and technology recommendations. This enables stakeholders to understand the full context of each finding and assess impact across the entire architecture lifecycle.

## Traceability Fields on ValidationFindingDto

| Field | Type | Description |
|-------|------|-------------|
| `requirementIds` | List<String> | Source requirements related to this finding |
| `decisionIds` | List<String> | Architecture decisions related to this finding |
| `elementIds` | List<UUID> | Architecture elements affected by this finding |
| `technologyRecommendationIds` | List<String> | Technology recommendations related to this finding |
| `ruleCategory` | RuleCategory | Classification of the rule that produced this finding |

## How Traceability Is Populated

### 1. Requirement IDs
Extracted from `ArchitectureElement.sourceRequirementId` and `ArchitectureDecision.supportingRequirements`. When a finding affects specific elements, their source requirements are traced back to the finding.

### 2. Element IDs
Derived from the affected components in a finding. When a finding references element names, those names are resolved to their UUIDs via the element map.

### 3. Decision IDs
Populated from `ArchitectureDecision` records associated with the same project. For compliance findings, all project decisions are linked for full context.

### 4. Technology Recommendation IDs
Populated from `TechnologyRecommendation` records. Technology names are used as recommendation identifiers for the finding.

### 5. Rule Category
Look up from the `ComplianceRule` in the knowledge base. Each compliance rule has an assigned `RuleCategory` (ARCHITECTURE, MAINTAINABILITY, etc.) that classifies the finding.

## Traceability Flow

```
Architecture Model Elements/Relationships
    |
    v
Validation Engine
    |-- Compliance findings: ruleCategory from ComplianceRule, traceability from affected components
    |-- Smell findings: traceability from detected elements
    |-- Rule-based findings: traceability from analyzed elements
    |
    v
ValidationFindingDto (enriched with traceability)
    |
    v
ValidationFinding entity (persisted to database)
    |
    v
API / Export (JSON, YAML, Markdown, HTML)
```

## Database Schema (validation_findings table)

| Column | Type | Description |
|--------|------|-------------|
| `rule_category` | rule_category_avce (enum) | Classification of the rule |
| `requirement_ids` | TEXT | Comma-separated requirement IDs |
| `decision_ids` | TEXT | Comma-separated decision IDs |
| `element_ids` | TEXT | Comma-separated element UUIDs |
| `technology_recommendation_ids` | TEXT | Comma-separated technology recommendation IDs |

## Use Cases

1. **Impact Analysis**: Given a requirement change, find all related validation findings
2. **Decision Audit**: Given an architecture decision, see all findings that relate to it
3. **Element Health**: Given an architecture element, view all findings affecting it
4. **Technology Risk**: Given a technology recommendation, assess related validation concerns
5. **Compliance Reporting**: Group findings by rule category for stakeholder dashboards
