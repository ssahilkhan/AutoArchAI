# Component Interactions

Detailed reference for every module in the AutoArchAI pipeline. Each section documents inputs, outputs, dependencies, interactions, owned database tables, REST endpoints, and main algorithms.

---

## Table of Contents

1. [Requirement Intelligence Module (RIM)](#1-requirement-intelligence-module-rim)
2. [Hybrid Requirement Reasoning Engine (HRRE)](#2-hybrid-requirement-reasoning-engine-hrre)
3. [Enterprise Software Architecture Decision Engine (ESADE)](#3-enterprise-software-architecture-decision-engine-esade)
4. [Intelligent Architecture Modeling Engine (IAME)](#4-intelligent-architecture-modeling-engine-iame)
5. [Shared Infrastructure](#5-shared-infrastructure)

---

## 1. Requirement Intelligence Module (RIM)

### Package

```
com.autoarchai.parser
```

### Inputs

| Input | Type | Source |
|-------|------|--------|
| Document bytes | `byte[]` | `StorageService` reads from local filesystem |
| File extension | `String` | `Document.fileExtension` (pdf, docx, txt) |
| Document ID | `UUID` | REST path variable |

### Outputs

| Output | Type | Consumed By |
|--------|------|-------------|
| Sections | `List<RequirementSectionDto>` | HRRE (via `ReasoningService`) |
| Requirements | `List<RequirementDto>` | HRRE, ESADE |
| Relationships | `List<RequirementRelationshipDto>` | HRRE |
| Keywords | `List<RequirementKeywordDto>` | HRRE consistency check |
| Parse result | `ParseResultDto` | HRRE context building |

### Dependencies

| Dependency | Purpose |
|-----------|---------|
| Apache PDFBox | PDF text extraction |
| Apache POI | DOCX text extraction |
| `StorageService` | Reading stored document bytes |
| `DocumentRepository` | Loading document metadata |
| `DocumentVersionRepository` | Loading latest document version |
| `RequirementSectionRepository` | Persisting sections |
| `RequirementRepository` | Persisting requirements |
| `RequirementKeywordRepository` | Persisting keywords |
| `RequirementRelationshipRepository` | Persisting relationships |

### Services That Call It

| Service | Method |
|---------|--------|
| `RequirementService` | `parseDocument(documentId, userId)` |
| `RequirementService` | `saveParseResult(documentId, parseResult)` |

### Database Tables Owned

| Table | Key Columns |
|-------|-------------|
| `requirement_sections` | id, document_id, section_number, section_title, section_level, parent_section_id, start_page, end_page |
| `requirements` | id, document_id, section_id, requirement_type, requirement_identifier, title, description, confidence_score, page_number, line_number, status, parent_requirement_id |
| `requirement_keywords` | id, requirement_id, keyword, weight |
| `requirement_relationships` | id, source_requirement_id, target_requirement_id, relationship_type |

### REST Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/documents/{documentId}/parse` | Trigger requirement extraction |
| GET | `/api/projects/{projectId}/requirements` | List all requirements for a project |
| GET | `/api/requirements/{id}` | Get single requirement with keywords |
| GET | `/api/documents/{documentId}/sections` | Get section hierarchy |
| GET | `/api/documents/{documentId}/relationships` | Get inter-requirement relationships |
| GET | `/api/documents/{documentId}/keywords` | Get all keywords for a document |
| DELETE | `/api/documents/{documentId}/requirements` | Clear all parsed data for a document |

### Main Algorithms

**Requirement Detection** (`RequirementDetectionEngine`)
- Scans every non-empty line, splits by sentence delimiters (`.`, `!`, `?`)
- For each sentence (minimum 10 chars), checks against ~45 requirement-indicator keywords from `RequirementKeywordDictionary`
- Filters out lines starting with section numbers or table-of-contents entries
- Merges adjacent requirements (consecutive lines in same section) into single requirements
- Returns `List<RawRequirement>` with keyword match maps

**Classification** (`RequirementClassifier`)
- Priority-ordered rule chain: CONSTRAINT > BUSINESS_RULE > EXTERNAL_SYSTEM > NON_FUNCTIONAL > FUNCTIONAL > OUTPUT > INPUT > NON_FUNCTIONAL > CONSTRAINT > ASSUMPTION > REFERENCE > GLOSSARY > BUSINESS_RULE > UNKNOWN
- Each rule checks text patterns and section title context
- Returns first matching `RequirementType`

**Confidence Scoring** (`ConfidenceScorer`)
- Five weighted factors: heading quality (15%), sentence structure (25%), keyword strength (25%), requirement indicators (20%), section consistency (15%)
- Sentence structure checks: starts with capital, ends with punctuation, contains subject (system/application/user), contains action verb
- Keyword strength: "shall"/"must" = 1.0, "may"/"might" = 0.4, others = 0.6
- Output range: 0.0 to 100.0

**Keyword Extraction** (`KeywordExtractor`)
- TF-based scoring with word length bonus: `TF * 10.0 * (1.0 + min(1.0, wordLength/12.0))`
- Filters ~100 stop words and ~40 domain-generic words ("system", "application", "shall")
- Returns top-10 keywords per requirement sorted by weight descending

**Relationship Building** (`RelationshipBuilder`)
- Strategy 1 (Usage): Regex detects "using the X" -> USES edge, "depends on / based on / relies on X" -> DEPENDS_ON edge
- Strategy 2 (Shared keywords): For every requirement pair, if >= 2 shared meaningful keywords (words > 3 chars) -> RELATED_TO edge

**Section Detection** (`SectionDetectionEngine`)
- Four regex patterns: numbered sections (`^(\d+(?:\.\d+)*)`), roman numerals (`^([IVXLCDM]+)`), appendices (`^Appendix\s+([A-Z])`), ALL-CAPS headings
- Builds parent-child hierarchy via nesting level tracking
- Estimates page numbers using 50-lines-per-page heuristic

---

## 2. Hybrid Requirement Reasoning Engine (HRRE)

### Package

```
com.autoarchai.reasoning
```

### Inputs

| Input | Type | Source |
|-------|------|--------|
| Document ID | `UUID` | REST path variable |
| Project ID | `UUID` | REST path variable |
| Parsed requirements | `ParseResultDto` | Assembled from DB by `ReasoningService` |
| Provider name | `String` | Optional request body field |
| Prompt template ID | `String` | Optional request body field |

### Outputs

| Output | Type | Consumed By |
|--------|------|-------------|
| Reasoning session | `ReasoningSession` | Persisted, returned in API responses |
| Observations | `List<ReasoningObservation>` | ESADE (via `DecisionRequest.aiObservations`) |
| Reasoning result | `ReasoningResultDto` | REST API response |

### Dependencies

| Dependency | Purpose |
|-----------|---------|
| `AIProviderFactory` | Runtime AI provider selection |
| `PromptEngine` | Template rendering |
| `ContextBuilder` | Context assembly with truncation |
| `EngineeringValidator` | Post-AI observation validation |
| `ReasoningSessionRepository` | Persisting sessions |
| `ReasoningObservationRepository` | Persisting observations |
| `RequirementRepository` | Loading parsed requirements for context |
| `RequirementSectionRepository` | Loading sections for context |
| `RequirementRelationshipRepository` | Loading relationships for context |

### Services That Call It

| Service | Method |
|---------|--------|
| `ReasoningService` | `reasonDocument(projectId, documentId, userId, request)` |
| `ReasoningService` | `saveReasoningResult(documentId, projectId, result)` |

### Database Tables Owned

| Table | Key Columns |
|-------|-------------|
| `reasoning_sessions` | id, document_id, project_id, prompt_version, ai_provider, processing_time_ms, token_usage, requirements_input_count, validation_status |
| `reasoning_observations` | id, session_id, requirement_id, observation_type, title, description, reason, evidence, supporting_requirement_ids, confidence, suggestion |

### REST Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/projects/{projectId}/documents/{documentId}/reason` | Trigger AI reasoning |
| GET | `/api/projects/{projectId}/documents/{documentId}/reasoning` | List reasoning sessions |
| GET | `/api/projects/{projectId}/documents/{documentId}/reasoning/{sessionId}` | Get specific session result |
| GET | `/api/projects/{projectId}/documents/{documentId}/issues` | Get MISSING/INCOMPLETE/INCONSISTENT observations |
| GET | `/api/projects/{projectId}/documents/{documentId}/ambiguities` | Get AMBIGUOUS observations |
| GET | `/api/projects/{projectId}/documents/{documentId}/duplicates` | Get DUPLICATE observations |
| GET | `/api/projects/{projectId}/documents/{documentId}/conflicts` | Get CONFLICTING observations |
| GET | `/api/projects/{projectId}/documents/{documentId}/summary` | Aggregated summary |

### Main Algorithms

**Context Building** (`ContextBuilder`)
- Enforces hard limits: `MAX_CONTEXT_CHARS = 8000`, `MAX_REQUIREMENTS_IN_CONTEXT = 100`
- Builds context maps with keys: `requirements`, `relationships`, `sectionContext`, `additionalContext`
- Token usage estimated as `totalCharacters / 4`

**Prompt Rendering** (`PromptEngine`)
- Template format: `{{variable}}` placeholders in user prompt string
- System prompt is static per template
- Validates all required variables are present before rendering
- Current version: `2.0.0`

**Observation Validation** (`EngineeringValidator`)
- Checks: type is valid `ObservationType`, confidence in [0.1, 1.0], title/description/reason/evidence are non-blank
- Cross-checks `supportingRequirementIds` against known requirement IDs
- Exception: `COMPLETENESS_GAP` and `MISSING_REQUIREMENT` are allowed zero supporting IDs
- Returns `true` only if ALL observations pass; partial failures result in `PARTIAL` validation status

**AI Provider Selection** (`AIProviderFactory`)
- Registered providers indexed by name
- `getProvider(name)`: exact match lookup with availability check
- `getDefaultProvider()`: first available real provider, fallback to mock
- All providers implement `AIProvider.analyze(systemPrompt, userPrompt)` returning raw JSON

---

## 3. Enterprise Software Architecture Decision Engine (ESADE)

### Package

```
com.autoarchai.decision
```

### Inputs

| Input | Type | Source |
|-------|------|--------|
| Project ID | `UUID` | REST path variable |
| Requirements | `List<RequirementInput>` | Request body, mapped from parsed requirements |
| Business rules | `List<String>` | Request body, free-text rules |
| AI observations | `List<String>` | Request body, from HRRE observations |

### Outputs

| Output | Type | Consumed By |
|--------|------|-------------|
| Architecture decisions | `List<ArchitectureDecisionDto>` | IAME (via `ArchitectureService.buildModel()`) |
| Decision explanations | `DecisionExplanation` | REST API, on-demand |
| Decision comparison | `DecisionCompareResult` | REST API |

### Dependencies

| Dependency | Purpose |
|-----------|---------|
| `RuleEngine` | Evaluating engineering rules against context |
| `KnowledgeBase` | Architectural pattern lookups (25 entries) |
| `ConflictResolver` | Rule vs AI arbitration |
| `ExplanationEngine` | Human-readable decision rationale |
| `ArchitectureDecisionRepository` | Persisting decisions |
| `DecisionHistoryEntryRepository` | Persisting version history |
| `EngineeringRuleRepository` | Loading database-stored rules |

### Services That Call It

| Service | Method |
|---------|--------|
| `DecisionEngine` | `generateDecisions(projectId, request)` |
| `DecisionEngine` | `getDecisions(projectId)` |
| `DecisionEngine` | `explainDecision(decisionId, projectId)` |
| `DecisionEngine` | `compareDecisions(projectId)` |

### Database Tables Owned

| Table | Key Columns |
|-------|-------------|
| `architecture_decisions` | id, project_id, decision_id, decision_name, reason, supporting_requirements, supporting_rules, supporting_ai_observation, confidence, priority, status, version, superseded_by |
| `decision_history` | id, decision_id, project_id, version, snapshot_json, change_type |
| `engineering_rules` | id, rule_id, rule_group, priority, condition_expression, recommendation, rationale, enabled |

### REST Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/projects/{projectId}/decisions` | Generate architecture decisions |
| GET | `/api/projects/{projectId}/decisions` | List active decisions |
| GET | `/api/projects/{projectId}/decisions/{decisionId}` | Get single decision |
| GET | `/api/projects/{projectId}/decisions/history` | Get version history |
| GET | `/api/projects/{projectId}/decisions/compare` | Compare two most recent versions |
| GET | `/api/projects/{projectId}/decisions/{decisionId}/explain` | Get full explanation |

### Main Algorithms

**Rule Evaluation** (`RuleEngine`)
- Custom condition mini-interpreter supporting: `||` (OR), `&&` (AND), `==`, `!=`, `>`, `<`, `>=`, `<=`
- Dot-notation field resolution: `requirements.users` walks `context["requirements"]["users"]`
- Quoted string equality: `== "low"` compares against string literal
- Boolean shorthand: bare field names treated as boolean checks
- All rules evaluated (no short-circuit), all matches collected
- Rules sorted by priority descending before evaluation

**Context Building** (`DecisionEngine.buildContext()`)
- Parses `RequirementInput.description` via keyword substring matching
- Sets boolean flags: `requirements.real_time_messaging`, `requirements.microservices`, `requirements.auto_scaling`, etc.
- Extracts `users` (numeric) and `teamCount` from context map
- Parses business rules strings for additional flags

**Conflict Resolution** (`ConflictResolver`)
- If AI recommendation is null/blank: no conflict, rule accepted as-is
- If rule and AI agree: no conflict
- If they differ: conflict flagged, rule selected, confidence reduced by 15%
- Base confidence from priority: CRITICAL=0.95, HIGH=0.85, MEDIUM=0.70, LOW=0.55

**Explanation Generation** (`ExplanationEngine`)
- Builds `why` narrative from matched rule and knowledge entry
- Collects evidence: confidence weight, applied rule, conflict resolution note
- Pulls trade-offs from matching `KnowledgeEntry` (advantages, disadvantages)
- Detects related alternatives via hardcoded pattern pairs (e.g. microservices/monolith, relational/document)

---

## 4. Intelligent Architecture Modeling Engine (IAME)

### Package

```
com.autoarchai.model
```

### Inputs

| Input | Type | Source |
|-------|------|--------|
| Project ID | `UUID` | REST path variable |
| Architecture decisions | `List<ArchitectureDecision>` | Loaded from `ArchitectureDecisionRepository` |

### Outputs

| Output | Type | Consumed By |
|--------|------|-------------|
| Architecture model | `ArchitectureModelDto` | REST API, future modules |
| Architecture graph | `ArchitectureGraphDto` | REST API, graph visualization |
| Validation result | `ValidationResult` | REST API |
| Serialized model | `String` (JSON/YAML) | Import/export |

### Dependencies

| Dependency | Purpose |
|-----------|---------|
| `ArchitectureBuilder` | Decision-to-element translation |
| `ConsistencyEngine` | Post-build validation |
| `QueryEngine` | In-memory model queries |
| `ModelSerializer` | JSON/YAML serialization |
| `ArchitectureGraph` | Graph data structure and algorithms |
| `ArchitectureModelRepository` | Persisting models |
| `ArchitectureElementRepository` | Persisting elements |
| `ArchitectureRelationshipRepository` | Persisting relationships |
| `ArchitectureDecisionRepository` | Loading upstream decisions |

### Services That Call It

| Service | Method |
|---------|--------|
| `ArchitectureService` | `buildModel(projectId)` |
| `ArchitectureService` | `getModel(projectId)` |
| `ArchitectureService` | `getModelById(modelId)` |
| `ArchitectureService` | `getGraph(modelId)` |
| `ArchitectureService` | `validate(modelId)` |
| `ArchitectureService` | `importModel(projectId, content, format)` |
| `ArchitectureService` | `exportModel(modelId, format)` |

### Database Tables Owned

| Table | Key Columns |
|-------|-------------|
| `architecture_models` | id, project_id, model_name, description, version, decision_version, generation_reason, element_count, relationship_count, is_valid, validation_error_count, snapshot_json |
| `architecture_elements` | id, model_id, element_type, name, description, source_decision_id, source_requirement_id, attributes_json, metadata_json |
| `architecture_relationships` | id, model_id, source_element_id, target_element_id, relationship_type, description, is_bidirectional, metadata_json |

### REST Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/projects/{projectId}/architecture-model` | Build model from decisions |
| GET | `/api/projects/{projectId}/architecture-model` | Get latest model |
| GET | `/api/architecture/{modelId}` | Get model by ID |
| GET | `/api/architecture/{modelId}/graph` | Get graph representation |
| GET | `/api/architecture/{modelId}/nodes` | Get all nodes |
| GET | `/api/architecture/{modelId}/edges` | Get all edges |
| GET | `/api/architecture/{modelId}/validation` | Validate model |
| GET | `/api/projects/{projectId}/architecture-model/history` | Get version history |
| POST | `/api/architecture/import` | Import model (JSON/YAML) |
| GET | `/api/architecture/{modelId}/export` | Export model (JSON/YAML) |

### Main Algorithms

**Decision-to-Component Mapping** (`ArchitectureBuilder.mapDecisionToComponents()`)
- Pattern-matches decision name and reason text against 10 known patterns
- Pattern triggers and their outputs:
  - "microservices" -> MODULE (Microservices module)
  - "event_driven" -> MESSAGE_QUEUE + SERVICE (EventBus + EventProcessor)
  - "layered" -> 3 MODULEs (Presentation, Business, Data layers)
  - "database"/"sql"/"nosql" -> DATABASE (Relational or Document)
  - "cache" -> CACHE (Distributed cache)
  - "security"/"auth"/"oauth" -> SECURITY_BOUNDARY
  - "api" -> API (External API interface)
  - "container"/"kubernetes" -> SERVICE (Container orchestrator)
  - "blue_green" -> DEPLOYMENT (Blue-green deployment)
  - "cqrs" -> 2 MODULEs (Command side + Query side)
- Fallback: generic COMPONENT if no pattern matches
- Deduplication via `elementRegistry` keyed by `TYPE:NAME`

**Inter-Element Edge Creation** (`ArchitectureBuilder.determineRelationshipType()`)
- Source-target type matrix:
  - SERVICE -> DATABASE: READS_FROM
  - SERVICE -> CACHE: READS_FROM
  - CONTROLLER -> SERVICE: CALLS
  - SERVICE -> MESSAGE_QUEUE: PUBLISHES
  - SECURITY_BOUNDARY -> SERVICE: SECURES
  - API -> SERVICE: EXPOSES
  - MODULE -> SERVICE: CONTAINS
  - Default: DEPENDS_ON

**Consistency Validation** (`ConsistencyEngine`)
- Six checks with severity levels:
  1. Orphan elements (WARNING): non-PROJECT elements with zero incident relationships
  2. Circular dependencies (ERROR): DFS cycle detection on DEPENDS_ON and CALLS edges
  3. Duplicate elements (WARNING): multiple elements with same `ElementType:name`
  4. Invalid relationships (ERROR): source or target UUID not in element set
  5. Broken references (ERROR): orphaned source/target IDs from a different angle
  6. Missing services (INFO): DATABASE exists without any SERVICE element

**Graph Pathfinding** (`ArchitectureGraph.findPath()`)
- BFS shortest path from source to target
- Returns ordered list of UUIDs or empty list if no path exists
- Time complexity: O(V + E)

**Cycle Detection** (`ArchitectureGraph.hasCycles()`)
- DFS with recursion stack tracking
- Returns `true` on first cycle found
- Time complexity: O(V + E)

**Strongly Connected Components** (`ArchitectureGraph.getStronglyConnectedComponents()`)
- Kosaraju's two-pass algorithm
- Pass 1: DFS to fill order stack
- Pass 2: DFS on transposed graph in stack order
- Returns `List<List<UUID>>` of component groups

**Model Serialization** (`ModelSerializer`)
- `serialize()`: Converts JPA entities to `SerializedModel` record, mapping UUIDs to strings and parsing JSONB strings to maps
- `toJson()`: Jackson `ObjectMapper` with pretty printer
- `toYaml()`: Jackson `ObjectMapper` with `YAMLFactory`
- `fromJson()`/`fromYaml()`: Reverse deserialization with format version checking

---

## 5. Shared Infrastructure

### Authentication

| Component | Path | Purpose |
|-----------|------|---------|
| `AuthController` | `com.autoarchai.controller` | Register, login, refresh, logout |
| `JwtService` | `com.autoarchai.security` | Token generation and validation |
| `CustomUserDetails` | `com.autoarchai.security` | Spring Security principal |
| `SecurityConfig` | `com.autoarchai.config` | JWT filter chain configuration |

### Storage

| Component | Path | Purpose |
|-----------|------|---------|
| `StorageService` | `com.autoarchai.storage` | Interface for file I/O |
| `LocalFileStorageService` | `com.autoarchai.storage` | Local filesystem implementation |

### Response Envelope

| Component | Path | Purpose |
|-----------|------|---------|
| `ApiResponse<T>` | `com.autoarchai.common` | Uniform JSON wrapper: `{ success, message, data, timestamp }` |

### Cache Configuration

| Cache Name | Key Type | Purpose |
|------------|----------|---------|
| `ruleEvaluations` | context hash | Caches rule engine evaluation results |
| `architectureModels` | project ID | Caches latest architecture model per project |

### Flyway Migrations

| Version | File | Purpose |
|---------|------|---------|
| V1 | `V1__init.sql` | Core entities: users, projects |
| V2 | `V2__document_pipeline.sql` | Document pipeline: documents, document_versions, document_metadata |
| V3 | `V3__rim.sql` | Requirement Intelligence Module: requirement_sections, requirements, requirement_keywords, requirement_relationships |
| V4 | `V4__hrre.sql` | Hybrid Requirement Reasoning Engine: reasoning_sessions, reasoning_observations |
| V5 | `V5__esade.sql` | Enterprise Software Architecture Decision Engine: architecture_decisions, engineering_rules, decision_history |
| V6 | `V6__iame.sql` | Intelligent Architecture Modeling Engine: architecture_models, architecture_elements, architecture_relationships |

---

*Last updated: Version 6.0.0 -- Intelligent Architecture Modeling Engine*
