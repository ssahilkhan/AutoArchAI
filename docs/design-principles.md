# Engineering Design Principles

**Permanent engineering principles governing all AutoArchAI development.**

These principles complement the [Engineering Rules](engineering-rules.md) and provide the philosophical foundation for every technical decision in the project.

---

## 1. Deterministic Before AI

Engineering rules are always authoritative. AI provides supplementary analysis but never determines pass/fail, generates final decisions, or overrides rule engine output. When AI and rules conflict, the rule wins. This ensures reproducibility, auditability, and research validity.

**Applies to:** ESADE conflict resolution, HRRE engineering validation, AVCE compliance evaluation.

---

## 2. Explainability Over Automation

Every architecture decision must include structured reasoning: why the decision was made, what evidence supports it, what trade-offs exist, and what alternatives were considered. A less accurate but explainable result is preferred over a more accurate black-box result.

**Applies to:** Decision explanations, observation evidence, validation findings, recommendation rationale.

---

## 3. Configuration Instead of Hardcoding

All thresholds, weights, limits, and tunable parameters are externalized to `application.yml` or YAML knowledge base files. No magic numbers in source code. Every configurable value must have a documented default and be overridable per environment.

**Applies to:** Smell detection thresholds, compliance weights, risk scores, context limits, AI provider settings.

---

## 4. Interface-Based Architecture

Every major engine exposes an interface. Implementations are injected via constructor DI. This enables testing with mocks, swapping implementations, and maintaining clean module boundaries.

**Interfaces:** `DecisionEngine`, `ReasoningEngine`, `ArchitectureModelBuilder`, `ConsistencyValidator`, `TechnologyRecommendationEngine`, `ComplianceEngine`, `SmellDetector`, `RiskAssessor`, `CoverageAnalyzer`, `TechnologyValidator`, `StorageService`, `AIProvider`.

---

## 5. Constructor Injection

All Spring bean dependencies are injected via constructors. No `@Autowired` field injection. Constructor injection makes dependencies explicit, enables immutability (`final` fields), and simplifies testing.

---

## 6. Evidence for Every Decision

No claim is made without supporting data. Architecture decisions cite rules and requirements. Validation findings cite elements and relationships. AI observations cite supporting requirement IDs. Confidence scores are derived from measurable factors.

---

## 7. Full Traceability

Every output traces back to its inputs. Findings link to requirements, decisions, elements, and technology recommendations. Decision history preserves every version. Validation runs record complete execution metadata. No orphaned results.

---

## 8. Backward Compatibility

New modules extend the pipeline without modifying existing modules. Database migrations are additive (never modify existing migrations). REST APIs are extended, never broken. Existing endpoints continue to work after every version.

---

## 9. Documentation with Every Feature

Every version includes: research documentation, ADRs for architectural decisions, release notes, CHANGELOG updates, README updates, and configuration references. No feature is considered complete without its documentation.

---

## 10. Testing Before Release

Every new class has a corresponding test class. All existing tests must pass before any release. Unit tests for engines and services. Integration tests for controllers. Repository tests for data access. Minimum 80% code coverage for new modules.

---

## 11. Module Isolation

Each module owns its database tables, entities, repositories, and REST endpoints. Modules communicate via service calls or shared entities by UUID reference, never by direct JPA relationship across module boundaries. This prevents cascading changes and enables independent evolution.

---

## 12. Idempotent Operations

Parsing, reasoning, and model building are safe to re-run. Re-parsing a document clears previous results. Re-building a model creates a new versioned snapshot. Re-running validation produces a new report. No operation produces side effects on repeated execution.

---

## 13. Security by Default

API keys are read from environment variables only. JWT tokens use HMAC-SHA256. Passwords are hashed with BCrypt. CORS is configured per environment. No default credentials in production profiles. Input validation on all DTOs via Bean Validation.

---

## 14. Structured Logging

All modules use MDC-based structured logging with fields: module, operation, correlationId, version, executionTimeMs. This enables log aggregation, distributed tracing, and performance monitoring without code changes.

---

## 15. Metrics Standardization

Every module implements `ModuleMetrics` with standardized counters: execution time, processing count, failure count, cache hits, cache misses. Metrics are thread-safe (`AtomicLong`) and feed into the future Research Dashboard.

---

*These principles are permanent and apply to all future development.*
*Established: v8.1.0 — Platform Stabilization*
