# Project Statistics

## Codebase Metrics
| Metric | Value |
|--------|-------|
| Total Java source files | 158 |
| Total lines of code | ~10,000+ |
| Number of packages | 15+ |
| Number of Flyway migrations | 6 |
| Database tables | 11 |
| REST API endpoints | 20+ |

## Test Metrics
| Metric | Value |
|--------|-------|
| Total test files | 44 |
| Total test methods | 250 |
| Passing tests | 250 |
| Failing tests | 0 |
| Test errors | 0 |
| Test success rate | 100% |
| Test categories | Unit, Integration |

## Module Distribution

### v1.0 — Authentication & Workspace
- Source files: ~15
- Tests: 33

### v2.0 — Document Pipeline
- Source files: ~10
- Tests: 33

### v3.0 — Requirement Intelligence Module
- Source files: ~15
- Tests: 57

### v4.0 — Hybrid Requirement Reasoning Engine
- Source files: ~20+
- Tests: 75

### v5.0 — ESADE
- Source files: ~15
- Tests: 53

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
| JUnit 5 | (via Spring Boot Starter) |
| Mockito | (via Spring Boot Starter) |
| H2 | (test only) |

## Security
- API keys: Environment variables only
- JWT: HMAC-SHA256
- Passwords: BCrypt
- AI: Optional (never required)
