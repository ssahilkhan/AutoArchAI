# AutoArchAI System Overview

## Project Vision

AutoArchAI is an intelligent software engineering platform that transforms Software Requirement Specification (SRS) documents into structured, explainable software architecture knowledge.

Instead of directly generating UML or source code, AutoArchAI follows a multi-stage reasoning pipeline that combines deterministic software engineering techniques with optional AI-assisted reasoning to produce a canonical Architecture Model.

All downstream artifacts -- including UML diagrams, technology recommendations, architecture validation, and quality scoring -- are generated from this Architecture Model.

---

## System Pipeline

The platform implements a seven-stage pipeline. Each stage consumes the output of the previous stage, producing progressively more refined architectural knowledge.

```
                           Software Requirement Specification
                                         |
                                         v
                    Requirement Intelligence Module (RIM)
                                         |
                                         v
              Hybrid Requirement Reasoning Engine (HRRE)
                                         |
                                         v
       Enterprise Software Architecture Decision Engine (ESADE)
                                         |
                                         v
         Intelligent Architecture Modeling Engine (IAME)
                                         |
                                         v
                        Canonical Architecture Model
                                         |
             +--------------+---------------+--------------+
             v              v               v              v
       UML Generator   Tech Recommender   Validator   Quality Scoring
           [v10]           [v7]            [v8]          [v9]
```

Each box below the Architecture Model represents a **planned** future module that will consume the canonical model as its sole input.

---

## Stage 1 -- Requirement Intelligence Module (RIM)

### Responsibility

Extracts structured requirements from raw SRS documents. Parses PDF, DOCX, and TXT files into hierarchical sections, detects requirement sentences, classifies them by type, assigns confidence scores, discovers inter-requirement relationships, and extracts weighted keywords.

### Input

| Parameter | Type | Description |
|-----------|------|-------------|
| `content` | `byte[]` | Raw binary content of the uploaded SRS document |
| `fileExtension` | `String` | One of: `pdf`, `docx`, `txt` |

### Output

`ParseResultDto` containing:

| Field | Type | Description |
|-------|------|-------------|
| `sections` | `List<RequirementSectionDto>` | Hierarchical document sections with parent-child links |
| `requirements` | `List<RequirementDto>` | Classified requirements with type-prefixed IDs (e.g. FR-001, NFR-003) |
| `relationships` | `List<RequirementRelationshipDto>` | Inter-requirement edges (DEPENDS_ON, USES, RELATED_TO) |
| `keywordCount` | `int` | Total weighted keywords extracted |
| `processingTimeMs` | `long` | Wall-clock processing time |

### Sub-Components

| Component | Responsibility |
|-----------|---------------|
| `TextExtractor` | Converts binary document bytes to plain text via Apache PDFBox (PDF), Apache POI (DOCX), or UTF-8 decode (TXT) |
| `SectionDetectionEngine` | Detects hierarchical document sections using four regex patterns: numbered (1.2.3), roman numerals (IV), appendices (Appendix A), and ALL-CAPS headings |
| `RequirementDetectionEngine` | Scans text sentence-by-sentence for requirement-indicator keywords (~45 patterns), filters noise, merges adjacent requirements |
| `RequirementClassifier` | Classifies each requirement into one of 11 types (FUNCTIONAL, NON_FUNCTIONAL, CONSTRAINT, BUSINESS_RULE, etc.) using a priority-ordered rule chain |
| `ConfidenceScorer` | Computes a 0-100 score using five weighted factors: heading quality, sentence structure, keyword strength, requirement indicators, section consistency |
| `RequirementIdentifierGenerator` | Assigns sequential type-prefixed IDs (FR-001, NFR-001, BR-001, CON-001) sorted by document position |
| `KeywordExtractor` | Extracts top-10 keywords per requirement using TF-weighted scoring with stop-word and domain-generic filtering |
| `RelationshipBuilder` | Discovers USES and DEPENDS_ON edges via regex pattern matching, and RELATED_TO edges via shared-keyword analysis |

### REST Trigger

```
POST /api/documents/{documentId}/parse
```

---

## Stage 2 -- Hybrid Requirement Reasoning Engine (HRRE)

### Responsibility

Analyzes parsed requirements using AI-assisted reasoning to identify quality issues: ambiguities, conflicts, duplicates, incompleteness, cross-reference problems, and gaps. Combines structured prompt engineering with provider-agnostic AI integration and engineering-grade validation.

### Input

| Parameter | Type | Description |
|-----------|------|-------------|
| `documentId` | `UUID` | Document to reason over (must already be parsed) |
| `projectId` | `UUID` | Owning project |
| `parseResult` | `ParseResultDto` | Assembled from database by `ReasoningService` |
| `providerName` | `String` | Optional. AI provider: `openai`, `ollama`, `openrouter`, `mock` |
| `promptTemplateId` | `String` | Optional. Defaults to `requirement-analysis` |

### Output

`ReasoningResult` containing:

| Field | Type | Description |
|-------|------|-------------|
| `session` | `ReasoningSession` | Metadata: provider, prompt version, token usage, validation status |
| `observations` | `List<ReasoningObservation>` | AI-identified issues with type, confidence, evidence, and suggestions |
| `processingTimeMs` | `long` | Total wall-clock time |
| `validated` | `boolean` | Whether all observations passed engineering validation |

### Observation Types

| Type | Description |
|------|-------------|
| `MISSING_REQUIREMENT` | An expected requirement is absent from the document |
| `AMBIGUOUS_REQUIREMENT` | A requirement has unclear or multiple interpretations |
| `CONFLICTING_REQUIREMENT` | Two or more requirements contradict each other |
| `DUPLICATE_REQUIREMENT` | Two or more requirements express the same thing |
| `INCOMPLETE_REQUIREMENT` | A requirement lacks necessary detail |
| `INCONSISTENT_REQUIREMENT` | Terminology or formatting inconsistencies |
| `CROSS_REFERENCE_ISSUE` | Broken or incorrect references between requirements |
| `COMPLETENESS_GAP` | A category of requirements is underrepresented |

### Sub-Components

| Component | Responsibility |
|-----------|---------------|
| `ContextBuilder` | Transforms parsed requirements into prompt-ready context maps with truncation limits (8000 chars for requirements, max 100 requirements) |
| `PromptEngine` | Manages versioned prompt templates with `{{variable}}` substitution. Four built-in templates: `requirement-analysis`, `cross-reference-validation`, `consistency-check`, `completeness-check` |
| `AIProviderFactory` | Runtime-selectable AI backend registry. Supports OpenAI, Ollama, OpenRouter, and Mock providers |
| `EngineeringValidator` | Validates AI observations against engineering rules: type validity, confidence thresholds (0.1-1.0), required text fields, referential integrity of supporting requirement IDs |

### AI Providers

| Provider | Backend | Config Key | Default Model |
|----------|---------|------------|---------------|
| `OpenAIProvider` | OpenAI API | `app.ai.openai.enabled` | `gpt-4` |
| `OllamaProvider` | Local Ollama | `app.ai.ollama.enabled` | `llama3` |
| `OpenRouterProvider` | OpenRouter API | `app.ai.openrouter.enabled` | `openai/gpt-4o` |
| `MockAIProvider` | Hardcoded JSON | `app.ai.mock-enabled` | N/A |

### REST Trigger

```
POST /api/projects/{projectId}/documents/{documentId}/reason
```

---

## Stage 3 -- Enterprise Software Architecture Decision Engine (ESADE)

### Responsibility

Evaluates parsed requirements against a deterministic rule engine and an in-memory architectural knowledge base. Optionally compares rule recommendations against AI observations via a conflict resolver. Produces versioned architecture decisions with confidence scores, explanations, and full audit history.

### Input

| Parameter | Type | Description |
|-----------|------|-------------|
| `projectId` | `UUID` | Owning project |
| `requirements` | `List<RequirementInput>` | Requirements with descriptions, priorities, and types |
| `businessRules` | `List<String>` | Free-text business rules parsed via keyword matching |
| `aiObservations` | `List<String>` | Optional AI observations from HRRE for comparison |

### Output

`List<ArchitectureDecisionDto>` containing:

| Field | Type | Description |
|-------|------|-------------|
| `decisionId` | `String` | Human-readable ID (e.g. DEC-a1b2c3d4-MICROSERVICES_ARCHITECTURE) |
| `decisionName` | `String` | Formatted name |
| `reason` | `String` | Composite reason from rule rationale, pattern name, and conflict resolution |
| `confidence` | `Double` | 0.0-1.0 confidence score |
| `priority` | `String` | CRITICAL, HIGH, MEDIUM, or LOW |
| `status` | `String` | PROPOSED (initial state) |
| `version` | `Integer` | Version number (starts at 1, incremented on re-evaluation) |
| `supportingRequirements` | `String` | Comma-separated requirement IDs and titles |
| `supportingRules` | `String` | Rule ID and rationale |
| `conflictResolutionNote` | `String` | How rule/AI conflicts were resolved (if any) |

### Sub-Components

| Component | Responsibility |
|-----------|---------------|
| `RuleEngine` | Loads 16 pre-defined rules from `engineering-rules.yml` plus runtime database rules. Evaluates conditions via a custom mini-interpreter supporting `\|\|`, `&&`, `==`, `!=`, `>`, `<` operators with dot-notation field resolution |
| `KnowledgeBase` | In-memory catalog of 25 architectural patterns across 7 categories: architecture patterns, design patterns, database patterns, messaging patterns, security patterns, caching patterns, deployment patterns |
| `ConflictResolver` | Arbitrates when rule and AI recommendations differ. **Engineering rules always win.** Confidence is reduced by 15% when a conflict exists |
| `ExplanationEngine` | Generates structured explanations with: why, evidence, trade-offs, alternatives, engineering references, and AI consultation status |

### Engineering Rules (16 pre-defined)

| Rule ID | Group | Priority | Condition | Recommendation |
|---------|-------|----------|-----------|----------------|
| SCALE-HORIZONTAL | scalability | 100 | users > 100k or concurrent > 10k | horizontal_scaling |
| SCALE-VERTICAL | scalability | 50 | 1k < users <= 100k | vertical_scaling |
| ARCH-EVENT-DRIVEN | architecture | 90 | real-time or async processing | event_driven_architecture |
| ARCH-MICROSERVICES | architecture | 85 | teams > 3 or independent deployment | microservices_architecture |
| ARCH-LAYERED | architecture | 40 | low complexity or teams <= 3 | layered_architecture |
| HA-LOAD-BALANCER | high_availability | 95 | high availability required | load_balancer |
| HA-MULTI-REGION | high_availability | 80 | disaster recovery or multi-region | multi_region_deployment |
| DB-ACID | database | 90 | financial transactions or strong consistency | acid_database |
| DB-NOSQL | database | 60 | high write throughput or unstructured data | nosql_database |
| CACHE-DISTRIBUTED | performance | 80 | read heavy and users > 5k | distributed_cache |
| SEC-ENCRYPTION | security | 95 | PII data or PCI compliance | encryption_at_rest_and_in_transit |
| SEC-OAUTH2 | security | 70 | third-party access or SSO | oauth2_authentication |
| DEPLOY-CONTAINER-ORCH | deployment | 85 | microservices and auto-scaling | container_orchestration |
| DEPLOY-BLUE-GREEN | deployment | 70 | zero downtime required | blue_green_deployment |
| MSG-PUBSUB | messaging | 75 | event notification or broadcast | publish_subscribe_messaging |
| CQRS | architecture | 65 | read/write separation or high ratio | cqrs_pattern |

### REST Trigger

```
POST /api/projects/{projectId}/decisions
```

---

## Stage 4 -- Intelligent Architecture Modeling Engine (IAME)

### Responsibility

Converts architecture decisions into a canonical, typed Architecture Model consisting of elements (nodes) and relationships (edges). Validates the model for consistency, constructs a directed graph with algorithmic support, and provides serialization for import/export. This is the system's **central output** -- all future modules consume this model.

### Input

| Parameter | Type | Description |
|-----------|------|-------------|
| `projectId` | `UUID` | Owning project |
| `decisions` | `List<ArchitectureDecision>` | Non-superseded decisions from the ESADE |

### Output

`ArchitectureModelDto` containing:

| Field | Type | Description |
|-------|------|-------------|
| `modelId` | `UUID` | Unique model identifier |
| `version` | `Integer` | Model version (incremented on each build) |
| `elementCount` | `int` | Number of architecture elements |
| `relationshipCount` | `int` | Number of architecture relationships |
| `isValid` | `boolean` | Whether the model passed all consistency checks |
| `validationErrorCount` | `int` | Number of validation errors |
| `elements` | `List<ArchitectureElementDto>` | All architecture elements |
| `relationships` | `List<ArchitectureRelationshipDto>` | All architecture relationships |
| `snapshot` | `String` | JSON-serialized immutable model snapshot |

### Element Types (19)

```
PROJECT, MODULE, SERVICE, COMPONENT, INTERFACE, CONTROLLER, REPOSITORY,
ENTITY, VALUE_OBJECT, AGGREGATE, EVENT, BOUNDED_CONTEXT, EXTERNAL_SYSTEM,
DATABASE, API, MESSAGE_QUEUE, CACHE, SECURITY_BOUNDARY, DEPLOYMENT
```

### Relationship Types (15)

```
CONTAINS, DEPENDS_ON, IMPLEMENTS, EXTENDS, CALLS, READS_FROM, WRITES_TO,
PUBLISHES, SUBSCRIBES, SECURES, EXPOSES, CONNECTS_TO, DEPLOYED_ON,
MAPPED_TO, GENERATED_FROM
```

### Sub-Components

| Component | Responsibility |
|-----------|---------------|
| `ArchitectureBuilder` | Pattern-matches decision text to create typed elements (e.g. "microservices" -> MODULE + SERVICE, "database" -> DATABASE, "security" -> SECURITY_BOUNDARY). Creates containment edges from root PROJECT element and inter-element edges based on a source-target type matrix |
| `ConsistencyEngine` | Post-build validation with 6 checks: orphan elements (WARNING), circular dependencies (ERROR), duplicate elements (WARNING), invalid relationships (ERROR), broken references (ERROR), missing services (INFO) |
| `QueryEngine` | In-memory query layer: find by type, by name, by decision source; transitive dependency/dependent traversal via BFS; count by type; find security boundaries, event producers/consumers |
| `ModelSerializer` | Bidirectional JSON/YAML serialization using Jackson. Format version "1.0.0". Supports import with UUID remapping and export in both formats |
| `ArchitectureGraph` | Directed graph with adjacency lists, supporting BFS pathfinding, DFS cycle detection, and Kosaraju's strongly connected components algorithm |

### Graph Algorithms

| Algorithm | Method | Complexity | Used By |
|-----------|--------|------------|---------|
| BFS shortest path | `findPath(source, target)` | O(V + E) | QueryEngine dependency traversal |
| DFS cycle detection | `hasCycles()` | O(V + E) | ConsistencyEngine |
| Kosaraju's SCC | `getStronglyConnectedComponents()` | O(V + E) | ConsistencyEngine |

### REST Trigger

```
POST /api/projects/{projectId}/architecture-model
```

---

## Stage 7 -- Architecture Quality Intelligence Engine (AQIE)

### Responsibility

Evaluates generated architectures across 14 quality dimensions, producing deterministic, reproducible quality scores. Identifies and categorizes technical debt across 6 categories with severity, impact, and effort estimation. Generates prioritized, actionable quality improvement recommendations. Produces multi-format reports (JSON, YAML, Markdown, HTML) for different stakeholders.

### Input

| Parameter | Type | Source |
|-----------|------|--------|
| `projectId` | `UUID` | REST path variable |

### Output

`QualityEvaluationDto` containing:

| Field | Type | Description |
|-------|------|-------------|
| `id` | `UUID` | Unique evaluation identifier |
| `projectId` | `UUID` | Owning project |
| `overallQualityScore` | `double` | Weighted average of all dimension scores (0-100) |
| `totalDimensionsEvaluated` | `int` | Number of dimensions scored (always 14) |
| `dimensionScores` | `List<QualityDimensionScoreDto>` | Per-dimension scores with evidence |
| `debtItems` | `List<TechnicalDebtItemDto>` | Identified technical debt |
| `recommendations` | `List<QualityRecommendationDto>` | Improvement recommendations |
| `evaluationStatus` | `EvaluationStatus` | RUNNING, COMPLETED, or FAILED |
| `executionTimeMs` | `long` | Wall-clock evaluation time |

### Quality Dimensions (14)

| Dimension | Base Score | Weight |
|-----------|-----------|--------|
| MAINTAINABILITY | 50.0 | 1.0 |
| SCALABILITY | 50.0 | 1.0 |
| RELIABILITY | 60.0 | 1.0 |
| SECURITY | 55.0 | 1.0 |
| PERFORMANCE_READINESS | 50.0 | 1.0 |
| AVAILABILITY | 55.0 | 1.0 |
| MODULARITY | 50.0 | 1.0 |
| COUPLING | 60.0 | 1.0 |
| COHESION | 55.0 | 1.0 |
| COMPLEXITY | 60.0 | 1.0 |
| TECHNICAL_DEBT | 65.0 | 1.0 |
| DEPLOYMENT_READINESS | 50.0 | 1.0 |
| EXTENSIBILITY | 50.0 | 1.0 |
| TESTABILITY | 45.0 | 1.0 |

### Sub-Components

| Component | Responsibility |
|-----------|---------------|
| `DefaultScoringEngine` | 14 dimension scorers consuming AVCE validation reports and IAME architecture models. Each scorer applies base scores, penalties for findings/smells/risks, and bonuses for positive architecture patterns |
| `DefaultTechnicalDebtEngine` | 6 debt analyzers (Architecture, Code, Technology, Security, Performance, Maintainability) that identify and categorize technical debt with severity, impact, and effort estimation |
| `DefaultQualityRecommendationEngine` | 4 recommendation generators (Dimension, Debt, Coupling, Testability) producing prioritized improvement suggestions based on scores and debt |
| `DefaultReportGenerator` | Serializes evaluations into JSON (Jackson), YAML (Jackson YAMLFactory), Markdown (StringBuilder), and HTML (StringBuilder with CSS) |
| `QualityService` | Orchestration: coordinates scoring, debt estimation, recommendation generation, report generation, and database persistence |
| `AqieMetrics` | Prometheus metrics for evaluations, dimensions, recommendations, debt items, and reports |

### Design Principles

1. **Deterministic Scoring** -- No AI or LLM calls in scoring calculations. Identical inputs always produce identical outputs.
2. **AI as Optional Explanation** -- AI available only for human-readable explanations when `ai-explanations-enabled=true`.
3. **Historical Immutability** -- Evaluations are append-only. Previous evaluations are never overwritten.
4. **Evidence-Based** -- Every score includes structured evidence and references to source data.
5. **Configurable Weights** -- Dimension weights are externalized to `app.aqie.dimension-weights`.

### REST Trigger

```
POST /api/projects/{projectId}/quality
```

---

## Data Flow Summary

| Stage | Module | Input Type | Output Type | REST Endpoint |
|-------|--------|-----------|-------------|---------------|
| Upload | DocumentService | Multipart file | Document entity | `POST /projects/{id}/documents` |
| Parse | RIM | `byte[]`, extension | `ParseResultDto` | `POST /documents/{id}/parse` |
| Reason | HRRE | `ParseResultDto` | `ReasoningResult` | `POST /projects/{id}/documents/{id}/reason` |
| Decide | ESADE | Requirements + rules + AI obs | `List<ArchitectureDecisionDto>` | `POST /projects/{id}/decisions` |
| Model | IAME | `List<ArchitectureDecision>` | `ArchitectureModelDto` | `POST /projects/{id}/architecture-model` |
| Validate | AVCE | ModelId + ProjectId | `ValidationReportDto` | `POST /projects/{id}/validate?modelId={id}` |
| Evaluate | AQIE | ProjectId (fetches VR + AM) | `QualityEvaluationDto` | `POST /projects/{id}/quality` |

---

## Key Design Principles

### Deterministic Rules First, AI Second

The ESADE's `ConflictResolver` always favors the engineering rule engine over AI observations. AI is treated as supplementary input. When they conflict, the rule wins and the confidence is reduced by 15%. This ensures reproducibility and auditability.

### Loose Coupling via UUID References

The model, decision, and reasoning modules reference `Project` and `Document` entities by UUID rather than JPA `@ManyToOne` relationships. This allows each subsystem to operate independently without cross-module JPA cascades.

### Idempotent Parsing

`RequirementService.parseDocument()` clears all existing requirement data for a document before re-parsing. Re-parsing is safe, repeatable, and produces identical results for identical input.

### Prompt Versioning

All HRRE prompt templates are versioned (currently v2.0.0). The version is recorded in each `ReasoningSession`, enabling reproducibility tracking and A/B testing of prompt strategies.

### Immutable Model Snapshots

Each call to `ArchitectureBuilder.build()` produces a new versioned `ArchitectureModel` with a JSON-serialized snapshot. Previous versions are never overwritten, providing a complete audit trail.

### Graph-First Architecture

The Architecture Model is represented as a directed graph from the moment it is built. All queries, validations, and traversals operate on this graph representation, enabling future modules to leverage graph algorithms natively.

---

## Technology Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 |
| Framework | Spring Boot 3.4.5 |
| Database | PostgreSQL (production), H2 (tests) |
| ORM | Spring Data JPA / Hibernate |
| Migrations | Flyway |
| Auth | JWT (jjwt) |
| Document Parsing | Apache PDFBox, Apache POI |
| AI Integration | OpenAI API, Ollama, OpenRouter |
| Serialization | Jackson (JSON), SnakeYAML |
| Caching | Spring Cache |
| Build | Maven |
| API Docs | SpringDoc OpenAPI / Swagger |

---

## Future Extension Points

The following modules are planned to consume the canonical Architecture Model:

| Version | Module | Responsibility |
|---------|--------|---------------|
| v7 | Technology Recommendation Engine | Recommend specific technologies, frameworks, and libraries for each architecture element |
| v8 | Architecture Validation & Compliance Engine | Validate the architecture model against industry standards, design principles, and organizational constraints |
| v9 | Architecture Quality Scoring Engine | Score the architecture on dimensions like modularity, scalability, maintainability, and security |
| v10 | UML Generation Engine | Generate PlantUML, Mermaid, or C4 model diagrams from the Architecture Model |
| v11 | Interactive Architecture Studio | Real-time collaborative architecture design with live validation and suggestion |
| v12 | Performance and Optimization Engine | Analyze architecture for performance bottlenecks and suggest optimizations |
| v13 | Enterprise Deployment | Multi-tenant deployment, role-based access control, audit logging, and compliance reporting |
| v14 | IEEE Research Package | Generate research-ready artifacts: methodology documentation, evaluation datasets, benchmark results, and publication materials |

---

## Stage 5 -- Architecture Validation & Compliance Engine (AVCE)

### Responsibility

Evaluates the canonical Architecture Model against industry standards, design principles, and organizational constraints. Produces a comprehensive validation report with findings, compliance scores, architecture smell detections, risk assessments, requirement coverage analysis, and technology compatibility checks. All validation is **deterministic** -- no AI dependency.

### Input

| Parameter | Type | Source |
|-----------|------|--------|
| `projectId` | `UUID` | REST path variable |
| `modelId` | `UUID` | REST query parameter (must exist in IAME) |

### Output

`ValidationReportDto` containing:

| Field | Type | Description |
|-------|------|-------------|
| `id` | `UUID` | Unique report identifier |
| `projectId` | `UUID` | Owning project |
| `modelId` | `UUID` | Validated model |
| `totalFindings` | `int` | Total count of all findings |
| `criticalCount` | `int` | CRITICAL severity findings |
| `errorCount` | `int` | ERROR severity findings |
| `warningCount` | `int` | WARNING severity findings |
| `infoCount` | `int` | INFO severity findings |
| `overallComplianceScore` | `double` | Average compliance score (0-100) |
| `riskScore` | `double` | Average risk score |
| `coverageScore` | `double` | Requirement coverage percentage (0-100) |
| `isValid` | `boolean` | `true` if zero CRITICAL and zero ERROR findings |
| `executionTimeMs` | `long` | Wall-clock validation time |
| `findings` | `List<ValidationFindingDto>` | All validation findings |
| `complianceScores` | `List<ComplianceScoreDto>` | Per-principle compliance scores |
| `smells` | `List<ArchitectureSmellDto>` | Detected architecture smells |
| `risks` | `List<RiskAssessmentDto>` | Risk assessments |
| `coverage` | `List<RequirementCoverageDto>` | Requirement coverage analysis |
| `technologyChecks` | `List<TechnologyCompatibilityDto>` | Technology pair compatibility |

### Sub-Components

| Component | Responsibility |
|-----------|---------------|
| `ComplianceEngine` | Evaluates 10 compliance principles (SRP, OCP, DIP, ISP, LSP, Clean Architecture, DRY, KISS, Separation of Concerns, SOLID aggregate) using element type analysis and relationship structure |
| `SmellDetector` | Detects 12 architecture smell types (God Component, Circular Dependency, Layer Violation, Orphan Component, Duplicate Responsibility, High Coupling, Low Cohesion, Excessive Dependencies, Missing Interface, Missing Boundary, Improper Database Access, Shared Mutable State) |
| `TechnologyValidator` | Validates pairwise technology compatibility against a rule matrix (10 built-in rules covering PostgreSQL, Redis, MongoDB, Kafka, Spring Security, Docker, H2, MySQL, gRPC, Elasticsearch) |
| `CoverageAnalyzer` | Tracks requirement coverage across three sources: Architecture Elements, Architecture Decisions, and Technology Recommendations |
| `RiskAssessor` | Evaluates 8 risk categories (Performance, Scalability, Security, Availability, Maintainability, Technical Debt, Reliability, Compliance) with impact * likelihood scoring |
| `ValidationKnowledgeBase` | Loads validation rules from YAML. Provides smell rules, compliance rules, compatibility rules, and risk rules. Falls back to 15 default validation rules if YAML is not found |

### REST Trigger

```
POST /api/projects/{projectId}/validate?modelId={modelId}
```

---

*Last updated: Version 9.0.0 — Architecture Quality Intelligence Engine (AQIE)*
