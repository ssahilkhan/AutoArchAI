# Validation Engine (AVCE)

## Overview

The Architecture Validation & Compliance Engine (AVCE) is a deterministic validation module that evaluates architecture models against industry standards, design principles, and organizational constraints. It consumes outputs from three upstream modules -- IAME (elements, relationships, models), ESADE (decisions), and ITRE (recommendations) -- and produces a comprehensive `ValidationReport` containing findings, compliance scores, smell detections, risk assessments, requirement coverage analysis, and technology compatibility checks.

AVCE has **no AI dependency**. All validation logic is rule-based and deterministic, ensuring reproducible results across runs.

## Architecture

```
ValidationEngine (interface)
    └── DefaultValidationEngine
            ├── ComplianceEngine (10 principles)
            │       └── DefaultComplianceEngine
            ├── SmellDetector (12 smell types)
            │       └── DefaultSmellDetector
            ├── TechnologyValidator (pairwise compatibility)
            │       └── DefaultTechnologyValidator
            ├── CoverageAnalyzer (3 coverage sources)
            │       └── DefaultCoverageAnalyzer
            ├── RiskAssessor (8 risk categories)
            │       └── DefaultRiskAssessor
            └── ValidationKnowledgeBase (YAML rules)
```

### Bean Names

| Bean Name | Class | Module |
|-----------|-------|--------|
| `avceValidationEngine` | `DefaultValidationEngine` | AVCE |
| `avceComplianceEngine` | `DefaultComplianceEngine` | AVCE |
| `avceSmellDetector` | `DefaultSmellDetector` | AVCE |
| `avceTechnologyValidator` | `DefaultTechnologyValidator` | AVCE |
| `avceCoverageAnalyzer` | `DefaultCoverageAnalyzer` | AVCE |
| `avceRiskAssessor` | `DefaultRiskAssessor` | AVCE |
| `avceKnowledgeBase` | `ValidationKnowledgeBase` | AVCE |

## Package

```
com.autoarchai.avce
├── controller/     ValidationController
├── service/        ValidationService
├── engine/         ValidationEngine, ComplianceEngine, SmellDetector,
│                   TechnologyValidator, CoverageAnalyzer, RiskAssessor
├── entity/         ValidationReport, ValidationFinding, ComplianceScore,
│                   ArchitectureSmell, RiskAssessment, RequirementCoverage,
│                   TechnologyCompatibility + enums
├── dto/            ValidationReportDto, ValidationFindingDto, ...
├── repository/     ValidationReportRepository, ...
├── knowledge/      ValidationKnowledgeBase, ValidationRule, SmellRule,
│                   ComplianceRule, TechnologyCompatibilityRule, RiskRule
├── metrics/        AvceMetrics
├── config/         ValidationEngineProperties
└── exception/      ValidationEngineException, ReportNotFoundException
```

## Validation Flow

```
Input: projectId + modelId
         │
         ▼
┌─────────────────────────────────────────┐
│ 1. Load ArchitectureModel from IAME     │
│ 2. Load ArchitectureElements            │
│ 3. Load ArchitectureRelationships       │
└─────────────┬───────────────────────────┘
              │
              ▼
┌─────────────────────────────────────────┐
│ 4. Run all engines in parallel:         │
│    a. SmellDetector.detectSmells()      │
│    b. ComplianceEngine.evaluate()       │
│    c. RiskAssessor.assessRisks()        │
│    d. TechnologyValidator.validate()    │
│    e. CoverageAnalyzer.analyze()        │
└─────────────┬───────────────────────────┘
              │
              ▼
┌─────────────────────────────────────────┐
│ 5. Aggregate findings into              │
│    ValidationReportDto                  │
│    - Count by severity                  │
│    - Compute overall compliance score   │
│    - Compute average risk score         │
│    - Compute coverage percentage        │
│    - Determine isValid (0 critical/err) │
└─────────────┬───────────────────────────┘
              │
              ▼
┌─────────────────────────────────────────┐
│ 6. Persist all data to 7 database tables │
│ 7. Return ValidationReportDto           │
└─────────────────────────────────────────┘
```

## Input

| Parameter | Type | Source |
|-----------|------|--------|
| `projectId` | `UUID` | REST path variable |
| `modelId` | `UUID` | REST query parameter |

## Output

`ValidationReportDto` containing:

| Field | Type | Description |
|-------|------|-------------|
| `id` | `UUID` | Unique report identifier |
| `projectId` | `UUID` | Owning project |
| `modelId` | `UUID` | Validated model |
| `totalFindings` | `int` | Total count of all findings |
| `criticalCount` | `int` | Findings with CRITICAL severity |
| `errorCount` | `int` | Findings with ERROR severity |
| `warningCount` | `int` | Findings with WARNING severity |
| `infoCount` | `int` | Findings with INFO severity |
| `overallComplianceScore` | `double` | Average of all compliance principle scores (0-100) |
| `riskScore` | `double` | Average of all risk assessment scores |
| `coverageScore` | `double` | Percentage of requirements covered (0-100) |
| `isValid` | `boolean` | `true` if zero CRITICAL and zero ERROR findings |
| `executionTimeMs` | `long` | Wall-clock validation time |
| `findings` | `List<ValidationFindingDto>` | All validation findings |
| `complianceScores` | `List<ComplianceScoreDto>` | Score per compliance principle |
| `smells` | `List<ArchitectureSmellDto>` | Detected architecture smells |
| `risks` | `List<RiskAssessmentDto>` | Risk assessments |
| `coverage` | `List<RequirementCoverageDto>` | Requirement coverage analysis |
| `technologyChecks` | `List<TechnologyCompatibilityDto>` | Technology pair compatibility |

## Validation Categories

23 categories covering all aspects of architecture quality:

| Category | Description |
|----------|-------------|
| `CLEAN_ARCHITECTURE` | Robert C. Martin's Clean Architecture principles |
| `LAYERED_ARCHITECTURE` | Traditional layering constraints |
| `HEXAGONAL_ARCHITECTURE` | Ports & adapters pattern |
| `MICROSERVICES` | Microservices-specific constraints |
| `EVENT_DRIVEN` | Event-driven architecture rules |
| `REST_BEST_PRACTICES` | REST API design standards |
| `SECURITY` | Security boundary and access rules |
| `SCALABILITY` | Horizontal and vertical scaling rules |
| `MAINTAINABILITY` | Code and architecture maintainability |
| `PERFORMANCE` | Performance-related constraints |
| `RELIABILITY` | Reliability and fault tolerance |
| `AVAILABILITY` | Availability and redundancy |
| `SOLID` | Aggregate SOLID compliance |
| `DRY` | Don't Repeat Yourself |
| `KISS` | Keep It Simple, Stupid |
| `SEPARATION_OF_CONCERNS` | Component separation |
| `DEPENDENCY_INVERSION` | High-level module independence |
| `SINGLE_RESPONSIBILITY` | One reason to change |
| `OPEN_CLOSED` | Extension without modification |
| `TECHNOLOGY_COMPATIBILITY` | Technology pair compatibility |
| `REQUIREMENT_COVERAGE` | Requirement traceability |
| `RISK_ASSESSMENT` | Risk identification and scoring |
| `ARCHITECTURE_SMELL` | Code and design smell detection |

## Severity Levels

| Severity | Description | Impact on `isValid` |
|----------|-------------|---------------------|
| `CRITICAL` | Architectural violation that must be fixed | Blocks validity |
| `ERROR` | Significant design issue that should be fixed | Blocks validity |
| `WARNING` | Design smell or risk that should be reviewed | Does not block |
| `INFO` | Informational observation for awareness | Does not block |

## Rules (YAML)

All validation rules are loaded from `classpath:rules/validation-rules.yml` at startup by `ValidationKnowledgeBase`. If the YAML file is not found, 15 default rules are loaded:

| Rule ID | Name | Category | Severity |
|---------|------|----------|----------|
| VAL-001 | Layer Dependency Direction | LAYERED_ARCHITECTURE | ERROR |
| VAL-002 | No Circular Dependencies | CLEAN_ARCHITECTURE | CRITICAL |
| VAL-003 | Controller Independence | CLEAN_ARCHITECTURE | ERROR |
| VAL-004 | Entity Independence | CLEAN_ARCHITECTURE | ERROR |
| VAL-005 | Service Layer Exists | LAYERED_ARCHITECTURE | WARNING |
| VAL-006 | API Boundary Definition | HEXAGONAL_ARCHITECTURE | WARNING |
| VAL-007 | Security Boundary Presence | SECURITY | WARNING |
| VAL-008 | Database Access Through Repository | CLEAN_ARCHITECTURE | ERROR |
| VAL-009 | Service Count Adequacy | MAINTAINABILITY | INFO |
| VAL-010 | Message Queue Usage for Async | EVENT_DRIVEN | INFO |
| VAL-011 | Cache Layer Defined | SCALABILITY | INFO |
| VAL-012 | No God Components | MAINTAINABILITY | ERROR |
| VAL-013 | Technology Compatibility | TECHNOLOGY_COMPATIBILITY | ERROR |
| VAL-014 | Requirement Traceability | REQUIREMENT_COVERAGE | WARNING |
| VAL-015 | Event Decoupling | EVENT_DRIVEN | WARNING |

## Deterministic Validation

AVCE is entirely deterministic. It has no AI dependency. All analysis is based on:

- **Structural analysis** of the architecture graph (elements, relationships, types)
- **Rule evaluation** from YAML-defined rules in `ValidationKnowledgeBase`
- **Threshold-based detection** (e.g., dependency counts, element ratios)
- **Graph algorithms** (DFS cycle detection for circular dependencies)

This ensures identical input produces identical output every time.

## Report Generation Formats

`ValidationService.exportReport()` supports four output formats:

| Format | Method | Description |
|--------|--------|-------------|
| `JSON` | Jackson `ObjectMapper` | Pretty-printed JSON of full `ValidationReportDto` |
| `YAML` | Jackson `YAMLFactory` | Pretty-printed YAML of full `ValidationReportDto` |
| `MARKDOWN` | Custom `generateMarkdown()` | Structured Markdown with sections for each report component |
| `HTML` | Custom `generateHtml()` | Styled HTML table with severity color coding |

### REST Endpoint

```
GET /api/projects/{projectId}/validation/export?format={JSON|YAML|MARKDOWN|HTML}
```

## Database Tables (V8)

| Table | Key Columns |
|-------|-------------|
| `validation_reports` | id, project_id, model_id, total_findings, critical_count, error_count, warning_count, info_count, overall_compliance_score, risk_score, coverage_score, is_valid, execution_time_ms, report_snapshot (JSONB) |
| `validation_findings` | id, report_id, finding_id, severity, category, rule_id, description, affected_components, evidence, recommended_fix, confidence, element_id, relationship_id |
| `validation_compliance_scores` | id, report_id, principle, score, max_score, total_rules, passed_rules, failed_rules, details |
| `architecture_smells` | id, report_id, smell_type, component_name, description, severity, evidence, recommended_fix, element_id |
| `risk_assessments` | id, report_id, risk_category, risk_score, impact, likelihood, description, mitigation, affected_components |
| `requirement_coverage` | id, report_id, requirement_id, requirement_title, is_covered, covered_by_decisions, covered_by_elements, covered_by_technologies, coverage_gaps |
| `technology_compatibility` | id, report_id, technology_a, technology_b, is_compatible, compatibility_status, description, recommendation |

## REST Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/projects/{projectId}/validate?modelId={modelId}` | Run full validation |
| GET | `/api/projects/{projectId}/validation` | Get latest validation report |
| GET | `/api/projects/{projectId}/validation/report` | Get validation report history |
| GET | `/api/projects/{projectId}/validation/risks` | Get risk assessments |
| GET | `/api/projects/{projectId}/validation/compliance` | Get compliance scores |
| GET | `/api/projects/{projectId}/validation/smells` | Get architecture smells |
| GET | `/api/projects/{projectId}/validation/coverage` | Get requirement coverage |
| GET | `/api/projects/{projectId}/validation/export?format=` | Export report in format |
