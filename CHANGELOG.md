# Changelog

All notable changes to AutoArchAI are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [10.10.0] — 2026-07-13

### Added
- **Final Version 10 Release — Production-Ready Full-Stack Platform**
- Comprehensive professional README.md with architecture diagram, tech stack, getting started, API reference, and version history
- Complete CHANGELOG.md with full version history (v1.0.0–v10.10.0) in correct chronological order
- Release asset placeholder files (screenshots, demo video, architecture diagrams)
- `.gitignore` updated to exclude `Backups/` and `Releases/` directories
- `assets/` directory for release documentation and screenshots

### Changed
- All version references updated to 10.10.0 across frontend and backend
- Backend health endpoint returns version 10.10.0
- Frontend application version displays 10.10.0
- Package version updated to 10.10.0

### Fixed
- Removed unused imports from AuthController, DocumentController, ReasoningController (9 unused Swagger imports)
- Removed unused `useThemeStore` import from SettingsPage
- Cleaned barrel exports in `components/index.ts` and `export/index.ts` (removed dead component exports)
- Removed dead utility functions (`formatDateTime`, `formatNumber`, `formatPercent`) from `utils/format.ts` and `utils/index.ts`
- Deleted dead component files: Toast.tsx, ProgressBar.tsx, ReportPreview.tsx, DownloadButton.tsx, NotificationArea.tsx
- Fixed 5 stale version references (9.0.0 → 10.10.0) in `docs/deployment/` documentation
- Deleted 10 stale root-level log files (`app_error*.log`, `app_output*.log`)
- Fixed CHANGELOG ordering (v5.0.0 was misplaced after v8.0.0)

### Cleaned
- Dead code: unused imports, dead exports, dead utility functions
- Dead files: 5 unused component files, 10 stale log files
- Stale documentation version references
- Unnecessary placeholder release notes

### Documentation
- README.md: Complete professional rewrite for v10.10.0
- CHANGELOG.md: Full version history reordered and completed
- docs/deployment/: Version references synchronized to 10.10.0
- assets/: Release placeholder files created

### Metrics
- 18 files changed, ~700 lines removed (dead code), ~300 lines added (docs)
- Dead imports cleaned: 10 across 4 files
- Dead exports cleaned: 7 across 2 barrel files
- Dead functions cleaned: 3 across 2 utility files
- Dead files deleted: 5 component files, 10 log files

---

## [10.9.0] — 2026-07-13

### Added
- **Production Readiness & Complete UI Integration**
- All 8 previously stub/placeholder pages now display real content:
  - RequirementsPage: standalone requirements viewer with search, filtering, and metrics
  - ArchitecturePage: tabbed view with decisions and architecture model, link to visualization
  - TechnologyPage: standalone technology recommendations viewer with alternatives
  - ValidationPage: standalone validation report viewer with risks, smells, and coverage
  - QualityPage: standalone quality evaluation viewer with dimension scores, debt, and recommendations
  - ReportsPage: report hub linking to Executive Dashboard, Results, and Export Center with format reference
  - SettingsPage: appearance settings (theme toggle), account info, about section, quick actions
  - ProfilePage: user profile display with account details
- Complete sidebar navigation: all project routes accessible from sidebar (Pipeline, Results, Executive Dashboard, Architecture Studio, Export)
- Breadcrumb navigation integrated into AppShell layout for all routes
- ProjectDetailPage now shows real requirement and decision counts in Quick Stats
- ProjectDetailPage pipeline progress shows completion status with checkmarks
- Sidebar organized into Project and Tools sections for clear workflow navigation

### Changed
- Frontend version updated to 10.9.0
- Package version updated to 10.9.0

---

## [9.0.0] — 2026-07-12

### Added
- **Architecture Quality Intelligence Engine (AQIE)**
- Deterministic scoring engine with 14 quality dimensions (Maintainability, Scalability, Reliability, Security, Performance Readiness, Availability, Modularity, Coupling, Cohesion, Complexity, Technical Debt, Deployment Readiness, Extensibility, Testability)
- Technical Debt Engine with 6 debt categories (Architecture, Code, Technology, Security, Performance, Maintainability) and severity/impact/effort estimation
- Rule-based Quality Recommendation Engine with four generators (dimension, debt, coupling, testability)
- Multi-format Report Generator (JSON, YAML, Markdown, HTML) with color-coded scores
- Historical evaluation storage (append-only, never overwrites)
- Configurable dimension weights via Spring Boot properties (`app.aqie.dimension-weights`)
- Configurable debt estimation thresholds (`app.aqie.debt-estimation`)
- Prometheus metrics collection via AqieMetrics
- Confidence calculation per dimension (0.0-1.0) based on input data availability
- Structured evidence model with validation, architecture, and technology references
- Flyway migration V9 (quality_evaluations, quality_dimension_scores, quality_debt_items, quality_recommendations, quality_reports)
- REST APIs: 6 endpoints under `/api/projects/{id}/quality`
- Quality DTOs: QualityEvaluationDto, QualityDimensionScoreDto, TechnicalDebtItemDto, QualityRecommendationDto, QualityMetricsDto
- JPA Entities: QualityEvaluation, QualityDimensionScore, QualityDebtItem, QualityRecommendation, QualityReport
- Custom exceptions: QualityEvaluationException, QualityReportNotFoundException
- 6 test classes covering controller, service, and all 4 engines
- Documentation: quality-model.md, scoring-algorithm.md, technical-debt.md, quality-dimensions.md, evaluation-methodology.md, quality-report-format.md, quality-recommendation-engine.md
- ADR-009: Architecture Quality Intelligence Engine

### Changed
- Health endpoint now returns version `9.0.0`
- README pipeline updated to include AQIE v9.0.0
- Architecture documentation updated with AQIE component interactions
- System overview updated with AQIE as Stage 7

### Configuration
- See `docs/research/version-9/evaluation-methodology.md` for all configurable properties

---

## [8.1.0] — 2026-07-11

### Added
- **Platform Stabilization**
- Engineering Design Principles document (`docs/design-principles.md`)
- Technical Debt Register (`docs/technical-debt.md`)
- Knowledge Base Migration Roadmap (`docs/future/knowledge-base-roadmap.md`)
- Human Review Workflow Design (`docs/future/human-review-workflow.md`)
- Benchmark Plan for IEEE evaluation (`docs/research/benchmark-plan.md`)
- Architecture Stabilization Review (`docs/architecture/stabilization-review.md`)
- Versioning Strategy document (`docs/versioning-strategy.md`)

### Changed
- Maven artifact version set to `1.0.0-SNAPSHOT` (stays until platform completion)
- Health endpoint now returns version `8.1.0`
- Versioning strategy documented: Maven stays at `1.0.0-SNAPSHOT`, Git tags for releases

### Fixed
- Health endpoint was returning version `0.0.0` instead of current release version
- CHANGELOG missing entries for v6.0.0, v7.0.0, v7.1.0
- Future Roadmap updated to reflect completed modules

---

## [8.0.0] — 2026-07-11

### Added
- **Architecture Validation & Compliance Engine (AVCE)**
- Compliance Engine evaluating 10 engineering principles with 11 rules
- SOLID principles: SRP, OCP, DIP, ISP, LSP
- Additional principles: DRY, KISS, Separation of Concerns, Clean Architecture, SOLID aggregate
- Architecture Smell Detector with 12 smell types
- Risk Assessor with 8 risk categories and configurable weights
- Requirement Coverage Analyzer tracing requirements across decisions, elements, and technologies
- Technology Compatibility Validator with pairwise checking
- End-to-end traceability linking findings to requirements, decisions, elements, and recommendations
- Rule Categories for classification (ARCHITECTURE, SECURITY, PERFORMANCE, MAINTAINABILITY, etc.)
- Validation Runs tracking full lifecycle of validation executions
- Performance metrics: execution time, rule evaluation timing, finding counts
- Validation Summary with aggregated compliance metrics
- Configurable thresholds for all compliance rules, smell detection, and risk weights
- Export formats: JSON, YAML, Markdown, HTML
- Flyway migration V8 (validation_runs, validation_reports, validation_findings, compliance_scores, architecture_smells, risk_assessments, requirement_coverage, technology_compatibility)
- REST APIs: 10 endpoints under `/api/projects/{id}/validation`
- 41 unit tests across 6 test classes

### Changed
- Finding severity levels: INFO, LOW, MEDIUM, HIGH, CRITICAL (replacing ERROR, WARNING)
- OpenAPI version bumped to 8.0.0
- All compliance thresholds configurable via `app.avce.compliance-thresholds`
- All smell thresholds configurable via `app.avce.smell-thresholds`
- Risk weights configurable via `app.avce.risk-weights`

### Configuration
- See `docs/research/version-8/configuration-reference.md` for all configurable properties

---

## [7.1.0] — 2026-07-11

### Added
- **Architecture Refactoring Release**
- Interface standardization for all 5 major engines (DecisionEngine, ReasoningEngine, ArchitectureModelBuilder, ConsistencyValidator, TechnologyRecommendationEngine)
- Module-prefixed bean names to prevent Spring bean collisions
- Configuration Properties classes (DecisionEngineProperties, TechnologyRecommendationProperties)
- Common Metrics interface (ModuleMetrics) with AbstractModuleMetrics base class
- Structured Logging utility (ModuleLogging) with MDC fields
- Standardized Exception Hierarchy (ModuleException base class)

### Changed
- DecisionController now uses DecisionService (fixing layering violation)
- All @Value field injection converted to constructor injection
- All @SuppressWarnings removed

### Fixed
- Layering violation: DecisionController → DecisionService → DecisionEngine (was Controller → Engine directly)

---

## [7.0.0] — 2026-07-11

### Added
- **Intelligent Technology Recommendation Engine (ITRE)**
- Technology Knowledge Base with technology entries and ratings
- Technology Rule Engine with configurable rules
- Recommendation Engine with confidence scoring
- Alternative Engine suggesting technology alternatives
- Compatibility Engine for pairwise technology checking
- Explanation Engine for recommendation rationale
- History Tracker for recommendation versioning
- Flyway migration V7 (technology_recommendations, recommendation_history, etc.)
- REST APIs under `/api/projects/{id}/recommendations`

### Known Limitations
- Technology knowledge base is in-memory
- No integration with external technology databases

---

## [6.0.0] — 2026-07-11

### Added
- **Intelligent Architecture Modeling Engine (IAME)**
- Architecture Builder converting decisions to typed elements (19 types) and relationships (15 types)
- Consistency Engine with 6 validation checks (orphans, cycles, duplicates, invalid refs, broken refs, missing services)
- Query Engine with in-memory graph queries (find by type, by name, transitive traversal)
- Model Serializer with bidirectional JSON/YAML support
- Architecture Graph with BFS pathfinding, DFS cycle detection, Kosaraju's SCC algorithm
- Flyway migration V6 (architecture_models, architecture_elements, architecture_relationships)
- REST APIs: 10 endpoints under `/api/projects/{id}/architecture-model`

### Known Limitations
- Graph algorithms operate on in-memory adjacency lists (not persistent)
- Model serialization format version is 1.0.0

---

## [5.0.0] — 2026-07-11

### Added
- **Enterprise Software Architecture Decision Engine (ESADE)**
- Architecture Knowledge Base with 25 entries across 7 pattern categories
- Configurable Rule Engine with YAML-based rule files (16 engineering rules)
- Decision Engine evaluating requirements, business rules, and AI observations
- Decision Conflict Resolver (engineering rules always authoritative)
- Decision Explanation Engine (why, evidence, trade-offs, alternatives)
- Decision History with versioning (never overwritten)
- Decision Comparison (added, removed, modified)
- REST APIs: 6 endpoints under `/api/projects/{id}/decisions`
- OpenRouter AI provider for optional AI enhancement

### Changed
- OpenAPI version bumped to 5.0.0
- GlobalExceptionHandler extended with decision exception handlers
- `application.yml` now includes `app.rules.file` and `openrouter` config

### Fixed
- KnowledgeBase.init() visibility from package-private to public
- RuleEngine constructor injection for testability

### Known Limitations
- Rule evaluation uses simple text-based condition parsing (not a full DSL)
- Knowledge base is in-memory with 25 entries (not yet database-backed)
- No visual dashboard for decision review
- No integration with external architecture frameworks (TOGAF, Zachman)
- YAML rule file must follow exact `RuleDefinition.RuleFile` structure

---

## [4.0.0] — 2026-07-11

### Added
- **Hybrid Requirement Reasoning Engine (HRRE)**
- Knowledge Model (`KnowledgeRequirement` record)
- AI Provider Abstraction (Mock, OpenAI, Ollama, OpenRouter providers)
- Prompt Engine with 4 templates, versioning, context injection
- Context Builder with auto-truncation (8000 chars / 100 requirements)
- Requirement Reasoning Engine orchestrating AI call + observation parsing
- Explainable AI: reason, evidence, supporting IDs, confidence
- Engineering Validation of AI output
- Flyway migration V4 (reasoning_sessions, reasoning_observations)
- JPA entities, repositories (session, observation)
- Reasoning Service orchestrating the full reasoning flow
- REST APIs: 8 endpoints under `/api/projects/{id}/documents/{id}/reasoning`
- OpenRouter provider reads API key from environment only (never hardcoded)

### Changed
- OpenAPI version bumped to 4.0.0
- GlobalExceptionHandler extended with reasoning exception handlers
- AI layer is optional — project works fully without AI

### Fixed
- MockAIProvider.init() visibility
- AIProviderFactory constructor conflict resolution
- ReasoningControllerTest security context setup
- ReasoningServiceTest mock wiring

### Known Limitations
- No real-time streaming AI responses
- Prompt templates are in-memory (not database-backed)
- No AI provider health checks or automatic failover
- Mock AI provider returns deterministic responses (not probabilistic)

---

## [3.0.0] — 2026-07-10

### Added
- **Requirement Intelligence Module (RIM)**
- Requirement extraction from PDF, DOCX, and TXT documents
- Section detection engine
- Requirement classification (functional, non-functional, constraint, etc.)
- Confidence scoring for extracted requirements
- Keyword extraction and weighting
- Relationship building between requirements
- Document pipeline with versioning and metadata extraction
- Document validation service
- Requirement repositories and services
- REST APIs for document upload and requirement management

### Changed
- OpenAPI version bumped to 3.0.0

### Known Limitations
- PDF extraction limited to text-based PDFs (no scanned document OCR)
- DOCX extraction supports basic formatting only
- Requirement classification accuracy depends on document quality
- Maximum file size limited to 50MB

---

## [2.0.0] — 2026-07-10

### Added
- **Document Pipeline**
- Document entity and versioning system
- Document metadata extraction
- File storage service (local filesystem)
- Document validation and duplicate detection
- Flyway migration V2 (documents, document_versions, document_metadata)

### Known Limitations
- Storage limited to local filesystem
- No cloud storage integration (S3, Azure Blob)

---

## [1.0.0] — 2026-07-10

### Added
- **Authentication & Authorization**
- User registration and login
- JWT-based authentication (access + refresh tokens)
- Role-based access control (USER, RESEARCHER, ADMIN)
- Password hashing with BCrypt
- **Project Workspace**
- Project CRUD operations
- Project ownership verification
- Project status management
- **Security**
- Spring Security filter chain
- CORS configuration
- Endpoint protection
- **Infrastructure**
- PostgreSQL integration with Flyway migrations
- H2 in-memory database for testing
- Docker compose for PostgreSQL
- Swagger/OpenAPI documentation
- Health checks (Spring Actuator)
- Logging configuration

### Known Limitations
- No OAuth2/OIDC integration yet
- No multi-tenancy support
- Default secrets in application.yml (must be overridden in production)
- No rate limiting on authentication endpoints

---

## Future Roadmap

| Version | Module | Status |
|---------|--------|--------|
| 6.0.0 | Intelligent Architecture Modeling Engine | Completed |
| 7.0.0 | Technology Recommendation Engine | Completed |
| 7.1.0 | Architecture Refactoring | Completed |
| 8.0.0 | Architecture Validation & Compliance Engine (AVCE) | Completed |
| 8.1.0 | Platform Stabilization | Completed |
| 9.0.0 | Architecture Quality Intelligence Engine (AQIE) | Completed |
| 10.0.0–10.10.0 | Full-Stack Application & Production Readiness | Completed |
| 11.0.0 | Research Dashboard | Planned |
| 12.0.0 | Performance Optimization | Planned |
| 13.0.0 | Production Deployment | Planned |
| 14.0.0 | IEEE Publication Package | Planned |
