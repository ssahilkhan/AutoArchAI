# Technical Debt Register

**Last updated: v8.1.0 — Platform Stabilization**

This document tracks known technical debt in AutoArchAI. Items are classified by priority and organized by category. This is a documentation-only review — no fixes are applied.

---

## High Priority

### TD-001: Knowledge Bases Are In-Memory

**Module:** ESADE, ITRE, AVCE
**Impact:** Data loss on application restart
**Description:** `KnowledgeBase` (25 architecture patterns), `TechnologyKnowledgeBase`, and `ValidationKnowledgeBase` are initialized in-memory at startup. No database persistence. Not suitable for production use where knowledge bases need to be updated, shared across instances, or versioned.
**Effort:** Medium
**Related:** `docs/future/knowledge-base-roadmap.md`

### TD-002: Rule Engine Uses Text-Based Condition Parsing

**Module:** ESADE
**Impact:** Limited expressiveness for complex conditions
**Description:** `RuleEngine` uses a custom mini-interpreter supporting `&&`, `||`, `==`, `!=`, `>`, `<` with dot-notation field resolution. Not a full DSL. Cannot express nested conditions, regex matching, set operations, or temporal logic.
**Effort:** High
**Recommendation:** Evaluate Drools, Easy Rules, or a custom ANTLR grammar for v10+.

### TD-003: Hardcoded Version Strings in AVCE

**Module:** AVCE
**Impact:** Version strings must be updated manually across multiple files
**Description:** `"8.0.0"` is hardcoded in `DefaultValidationEngine.java` (3 locations), `ValidationRun.java`, and `ValidationReport.java`. No single source of truth for the validation engine version.
**Effort:** Low
**Recommendation:** Extract to a constant or configuration property.

---

## Medium Priority

### TD-004: No Cross-Document Requirement Analysis

**Module:** RIM
**Impact:** Duplicate or conflicting requirements across documents go undetected
**Description:** RIM processes one document at a time. No mechanism to detect duplicate requirements, conflicting specifications, or consistency gaps across multiple SRS documents in the same project.
**Effort:** Medium

### TD-005: No Human-in-the-Loop Workflow

**Module:** ESADE
**Impact:** All decisions are fully automated with no review mechanism
**Description:** Architecture decisions are generated and persisted without human review. No accept/reject/modify workflow. No decision approval status beyond PROPOSED.
**Effort:** High
**Related:** `docs/future/human-review-workflow.md`

### TD-006: Context Truncation Loses Information

**Module:** HRRE
**Impact:** Large SRS documents lose requirements during AI reasoning
**Description:** `ContextBuilder` enforces hard limits: 8000 characters and 100 requirements maximum. Large documents are silently truncated. No warning or chunking strategy.
**Effort:** Medium
**Recommendation:** Implement chunked reasoning with result aggregation.

### TD-007: Monolith Limits Horizontal Scaling

**Module:** Platform-wide
**Impact:** Single application server limits throughput
**Description:** All modules run in a single Spring Boot application. No event bus, message queue, or service mesh between pipeline stages. Pipeline stages are tightly coupled via service calls.
**Effort:** High
**Note:** Acceptable for research/academic use. Would need microservice decomposition for enterprise deployment.

### TD-008: No AI Provider Comparison Framework

**Module:** HRRE
**Impact:** No systematic way to compare decision quality across AI providers
**Description:** Provider abstraction exists (`AIProvider` interface with Mock, OpenAI, Ollama, OpenRouter implementations). However, no harness for running the same input through all providers and comparing outputs, latency, or cost.
**Effort:** Medium

---

## Low Priority

### TD-009: Single Database Instance

**Module:** Platform-wide
**Impact:** All modules share one PostgreSQL instance
**Description:** No database-per-module isolation. Schema separation via Flyway, but all tables share connection pool and storage. Acceptable for current scale.

### TD-010: No Cloud Storage Integration

**Module:** Document Pipeline
**Impact:** File storage limited to local filesystem
**Description:** `LocalFileStorageService` stores files on disk. No S3, Azure Blob, or GCS integration. Not suitable for multi-instance deployment.
**Effort:** Low

### TD-011: Simple Levenshtein for Duplicate Detection

**Module:** AVCE
**Impact:** May miss semantically similar component names
**Description:** Smell detector uses Levenshtein edit distance < 3 for `DUPLICATE_RESPONSIBILITY` detection. Purely string-based. No semantic similarity, embedding comparison, or synonym detection.
**Effort:** Low

### TD-012: No Performance Benchmarks

**Module:** Platform-wide
**Impact:** No baseline measurements for optimization
**Description:** No JMH benchmarks, load tests, or throughput measurements. Pipeline latency per stage is unknown. Memory and CPU usage profiles are undocumented.
**Effort:** Medium
**Related:** `docs/research/benchmark-plan.md`

### TD-013: No Long-Term Decision Tracking Analysis

**Module:** ESADE
**Impact:** Decision evolution trends are not analyzed
**Description:** `DecisionHistoryEntry` preserves snapshots, but no analysis of how decisions evolve over time, which decisions are most stable, or which are frequently overturned.
**Effort:** Medium

### TD-014: Missing V2.0.0 and V6.0.0 Git Tags

**Module:** Git
**Impact:** Incomplete tag history
**Description:** Git tags skip v2.0.0 (Document Pipeline) and v6.0.0 (IAME initial). Tags exist for v1.0.0, v3.0.0, v4.0.0, v5.0.0, v7.1.0, v8.0.0.
**Effort:** Low
**Recommendation:** Historical tags can be added retroactively if needed for release documentation.

### TD-015: Missing ADRs for IAME, ITRE, and AVCE

**Module:** Documentation
**Impact:** Three major modules lack formal ADRs
**Description:** ADRs exist for v1-v5 modules (ADR-001 through ADR-008). No ADRs written for IAME (v6/v7), ITRE (v7), or AVCE (v8). Architectural decisions for these modules are documented in release notes and research docs but not in formal ADR format.
**Effort:** Low
**Recommendation:** Create ADR-009 (IAME), ADR-010 (ITRE), ADR-011 (AVCE) retroactively.

---

## Summary

| Priority | Count | Effort Range |
|----------|-------|--------------|
| High | 3 | Low-High |
| Medium | 5 | Medium-High |
| Low | 7 | Low-Medium |
| **Total** | **15** | |

---

*This document is updated as new debt is identified or existing debt is resolved.*
