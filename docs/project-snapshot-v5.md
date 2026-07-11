# Project Snapshot — Version 5.0.0

**Date:** 2026-07-11
**Status:** Release Complete

## Current Architecture

```
AutoArchAI — Modular Monolith
├── Authentication Layer (v1.0) — JWT, RBAC, Spring Security
├── Document Pipeline (v2.0) — Upload, Versioning, Validation, Storage
├── Requirement Intelligence Module (v3.0) — Extraction, Classification, Relationships
├── Hybrid Requirement Reasoning Engine (v4.0) — AI Analysis, Explainability, Validation
└── Enterprise Software Architecture Decision Engine (v5.0) — Rules, Knowledge, Decisions
```

**Architecture Style:** Layered monolith with pipeline processing and plugin AI abstraction

**Data Flow:**
```
Requirement Document
  → TextExtractor → SectionDetector → RequirementDetector
  → Classifier → RelationshipBuilder
  → (optional) AI Analysis → Rule Evaluation
  → Conflict Resolution → Architecture Decision
```

## Completed Modules

| Version | Module | Key Components |
|---------|--------|----------------|
| v1.0.0 | Auth & Workspace | JWT auth, RBAC, project CRUD, Spring Security |
| v2.0.0 | Document Pipeline | File upload, versioning, validation, metadata extraction |
| v3.0.0 | Requirement Intelligence | PDF/DOCX/TXT parsing, classification, confidence scoring |
| v4.0.0 | Hybrid Reasoning | AI providers, prompt engine, explainability, engineering validation |
| v5.0.0 | Decision Engine | Knowledge base, rule engine, conflict resolver, decision history |

## Pending Modules (Roadmap)

| Version | Module | Status |
|---------|--------|--------|
| v6.0.0 | Intelligent Architecture Modeling Engine | Planned |
| v7.0.0 | Technology Recommendation Engine | Planned |
| v8.0.0 | Architecture Validation Engine | Planned |
| v9.0.0 | Architecture Quality Scoring Engine | Planned |
| v10.0.0 | Interactive Architecture Studio | Planned |
| v11.0.0 | Research Dashboard | Planned |
| v12.0.0 | Performance Optimization | Planned |
| v13.0.0 | Production Deployment | Planned |
| v14.0.0 | IEEE Publication Package | Planned |

## Current Test Count

| Category | Count |
|----------|-------|
| Total test files | 44 |
| Total test methods | 250 |
| Passing | 250 |
| Failing | 0 |
| Skipped | 0 |
| Success rate | 100% |

## Current Database Tables

| Table | Version | Description |
|-------|---------|-------------|
| users | V1 | User accounts |
| projects | V1 | Project workspaces |
| refresh_tokens | V1 | JWT refresh tokens |
| documents | V2 | Uploaded documents |
| document_versions | V2 | Document version history |
| document_metadata | V2 | Document metadata |
| requirement_sections | V3 | Detected document sections |
| requirements | V3 | Extracted requirements |
| requirement_relationships | V3 | Requirement dependencies |
| requirement_keywords | V3 | Extracted keywords |
| reasoning_sessions | V4 | AI reasoning sessions |
| reasoning_observations | V4 | AI observations |
| architecture_decisions | V5 | Generated decisions |
| decision_history | V5 | Decision version history |
| engineering_rules | V5 | Configurable rules |

**Total: 15 tables, 5 Flyway migrations, 12 enum types**

## Current REST APIs

| Module | Endpoints | Base Path |
|--------|-----------|-----------|
| Auth | 4 | `/api/auth` |
| Users | 4 | `/api/users` |
| Projects | 5 | `/api/projects` |
| Documents | 4 | `/api/projects/{id}/documents` |
| Requirements | 7 | `/api/projects/{id}/documents/{id}` |
| Reasoning | 8 | `/api/projects/{id}/documents/{id}` |
| Decisions | 6 | `/api/projects/{id}/decisions` |
| Health | 1 | `/api/health` |

**Total: 39 REST API endpoints**

## Known Technical Debt

1. **In-memory knowledge base** — 25 entries lost on restart; needs database backing for production
2. **Text-based rule engine** — condition parsing limited to `&&`, `||`, comparators; no full DSL
3. **Single-database monolith** — all modules share one PostgreSQL instance
4. **No event bus** — pipeline stages tightly coupled via service calls
5. **README version mismatch** — health check example shows v3.0.0 (should be v5.0.0)
6. **Architecture review Spring Boot version** — listed as 3.3.10 (actual: 3.4.5)

## Current Research Contribution

AutoArchAI's research contribution is the **Hybrid Decision Framework**: a system that combines deterministic rule-based reasoning with optional AI enhancement, where engineering rules are always authoritative over AI suggestions. This is validated through:

1. **Explainability** — every decision includes why, evidence, trade-offs, and alternatives
2. **Engineering validation** — deterministic checks catch AI errors before they become decisions
3. **Conflict resolution** — transparent weighted scoring (70% rules, 30% AI) with documented rationale
4. **Decision history** — versioned snapshots enabling longitudinal analysis
5. **Optional AI** — the system works fully without AI, enabling controlled comparison studies

## Overall Project Status

- **Version:** 5.0.0 (ESADE)
- **Phase:** Research Phase (documentation and validation before v6)
- **Health:** Clean — no warnings, no failures, no technical blockers
- **Blockers:** None
- **Next Step:** Wait for user instructions before beginning v6
