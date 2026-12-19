# Rule Categories

## Overview
Rule Categories provide a classification taxonomy for validation findings, enabling users to filter, group, and prioritize findings by their domain concern.

## RuleCategory Enum Values

| Category | Description | Example Rules |
|----------|-------------|---------------|
| `ARCHITECTURE` | Structural design and architectural pattern violations | SRP-001, OCP-001, OCP-002, DIP-001, ISP-001, LSP-001, SOC-001, CA-001 |
| `SECURITY` | Security-related findings | Security vulnerability detection rules |
| `PERFORMANCE` | Performance-related findings | Performance bottleneck detection |
| `MAINTAINABILITY` | Code maintainability concerns | DRY-001, KISS-001 |
| `RELIABILITY` | System reliability concerns | Reliability risk assessments |
| `SCALABILITY` | Scalability concerns | Scalability risk assessments |
| `TECHNOLOGY` | Technology compatibility findings | Technology compatibility checks |
| `REQUIREMENTS` | Requirement traceability and coverage | Requirement coverage analysis |
| `COMPLIANCE` | Overall compliance aggregation | SOLID-001 (aggregated SOLID score) |

## Compliance Principle to Category Mapping

| Principle | Category | Rule IDs |
|-----------|----------|----------|
| SINGLE_RESPONSIBILITY | ARCHITECTURE | SRP-001 |
| OPEN_CLOSED | ARCHITECTURE | OCP-001, OCP-002 |
| DEPENDENCY_INVERSION | ARCHITECTURE | DIP-001 |
| INTERFACE_SEGREGATION | ARCHITECTURE | ISP-001 |
| LISKOV_SUBSTITUTION | ARCHITECTURE | LSP-001 |
| DRY | MAINTAINABILITY | DRY-001 |
| KISS | MAINTAINABILITY | KISS-001 |
| SEPARATION_OF_CONCERNS | ARCHITECTURE | SOC-001 |
| CLEAN_ARCHITECTURE | ARCHITECTURE | CA-001 |
| SOLID | COMPLIANCE | SOLID-001 |

## How RuleCategory Is Populated

1. **ComplianceRule** entity has a `ruleCategory` field set during knowledge base initialization
2. **DefaultComplianceEngine.buildFinding()** looks up the rule category from the knowledge base when creating `ComplianceFindingDto`
3. **DefaultValidationEngine.convertComplianceFinding()** propagates the `ruleCategory` from `ComplianceFindingDto` to `ValidationFindingDto`
4. **ValidationFinding** entity persists the `rule_category` column to the database

## API Usage
- Filter findings by category: Use `ruleCategory` field in `ValidationFindingDto`
- Group findings: Aggregate by `ruleCategory` in the findings list
- Dashboard views: Display findings grouped by architecture, maintainability, compliance, etc.
