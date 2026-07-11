# Changelog

All notable changes to AutoArchAI are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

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
| 6.0.0 | Intelligent Architecture Modeling Engine | Planned |
| 7.0.0 | Technology Recommendation Engine | Planned |
| 8.0.0 | Architecture Validation Engine | Planned |
| 9.0.0 | Architecture Quality Scoring Engine | Planned |
| 10.0.0 | Interactive Architecture Studio | Planned |
| 11.0.0 | Research Dashboard | Planned |
| 12.0.0 | Performance Optimization | Planned |
| 13.0.0 | Production Deployment | Planned |
| 14.0.0 | IEEE Publication Package | Planned |
