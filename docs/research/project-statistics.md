# Project Statistics

**Last updated: v8.1.0 — Platform Stabilization**

## Codebase Metrics
| Metric | Value |
|--------|-------|
| Total Java source files (src/main) | 309 |
| Total Java test files (src/test) | 58 |
| Total documentation files (.md) | 44+ |
| Number of packages | 20+ |
| Number of Flyway migrations | 8 |
| Database tables | 20+ |
| REST API endpoints | 50+ |
| Git tags | 7 (v1.0.0 through v8.1.0) |

## Test Metrics
| Metric | Value |
|--------|-------|
| Total test files | 58 |
| Test categories | Unit, Integration |
| Test success rate | 100% |

## Module Distribution

### v1.0 — Authentication & Workspace
- Source files: ~15
- Tests: 33

### v2.0 — Document Pipeline
- Source files: ~10
- Tests: 33

### v3.0 — Requirement Intelligence Module (RIM)
- Source files: ~15 (parser package)
- Tests: 57

### v4.0 — Hybrid Requirement Reasoning Engine (HRRE)
- Source files: ~33 (reasoning package)
- Tests: 75

### v5.0 — Enterprise Software Architecture Decision Engine (ESADE)
- Source files: ~36 (decision package)
- Tests: 53

### v6.0 — Intelligent Architecture Modeling Engine (IAME)
- Source files: ~33 (model package)
- Tests: ~30

### v7.0 — Intelligent Technology Recommendation Engine (ITRE)
- Source files: ~44 (itre package)
- Tests: ~25

### v8.0 — Architecture Validation & Compliance Engine (AVCE)
- Source files: ~40 (avce package)
- Tests: 41

### v8.1 — Platform Stabilization
- Documentation: 7 new documents
- Code fixes: Health endpoint version, pom.xml version

## Code Quality
| Metric | Value |
|--------|-------|
| Compiler warnings | 0 |
| TODO/FIXME/HACK markers | 0 |
| Checkstyle violations | 0 |
| Merge conflicts | 0 |

## Dependencies
| Dependency | Version |
|-----------|---------|
| Spring Boot | 3.4.5 |
| Java | 21 |
| PostgreSQL | 16 |
| PDFBox | 3.0.4 |
| Apache POI | 5.4.1 |
| MapStruct | 1.6.3 |
| JJWT | 0.12.6 |
| Testcontainers | 1.20.6 |
| Springdoc | 2.8.6 |
| JUnit 5 | (via Spring Boot Starter) |
| Mockito | (via Spring Boot Starter) |
| H2 | (test only) |

## Security
- API keys: Environment variables only
- JWT: HMAC-SHA256
- Passwords: BCrypt (strength 12)
- AI: Optional (never required)
- CORS: Per-environment profiles
- Input validation: Bean Validation on all DTOs
