# Architecture Review

## System Overview
AutoArchAI transforms software requirement documents into architecture decisions through a 5-version pipeline:
1. Auth + Workspace (v1.0) → Document Pipeline (v2.0) → RIM (v3.0) → HRRE (v4.0) → ESADE (v5.0)

## Architecture Style
- **Monolith (modular)**: Single Spring Boot application
- **Layered**: Controller → Service → Repository (with cross-cutting concerns)
- **Pipeline**: Sequential processing stages connected via service orchestration
- **Plugin**: AI Provider Abstraction enables interchangable AI backends

## Strengths
1. **Separation of concerns**: Each version adds a distinct layer without modifying previous layers
2. **Optional AI**: Application works fully without AI (using Mock provider)
3. **Explainable**: Every decision has traceable reasoning and evidence
4. **Testable**: 250 tests, clean interfaces for mocking
5. **Secure**: API keys from environment only, engineering validation as safety layer

## Weaknesses
1. **Monolith scaling**: Single application server limits vertical scaling
2. **In-memory knowledge base**: Lost on restart, not suitable for production
3. **Text-based rule engine**: Limited expressiveness for complex conditions
4. **Single database**: All modules share one PostgreSQL instance
5. **No event bus**: Pipeline stages are tightly coupled via service calls

## Data Flow
Requirement Document → TextExtractor → SectionDetector → RequirementDetector → Classifier → RelationshipBuilder → (optional) AI Analysis → Rule Evaluation → Conflict Resolution → Architecture Decision

## Database Schema
- 6 Flyway migrations (V1-V5 + repeatable)
- 11 tables across all modules
- JSONB for decision history snapshots
- Enums for type safety (12 enum types)

## Technology Stack
- **Language**: Java 21
- **Framework**: Spring Boot 3.4.5
- **Build**: Maven 3.9.9
- **Database**: PostgreSQL 16
- **Testing**: JUnit 5, Mockito, H2
- **Document Processing**: PDFBox 3.0.4, Apache POI 5.4.1
- **AI**: OpenAI, Ollama, OpenRouter (all optional)
- **Validation**: Hibernate Validator
- **Mapping**: MapStruct

## Deployment
- Port: 8080 (Tomcat embedded)
- Health endpoint: `/api/health`
- Database: localhost:5432/autoarchai
- Startup: `mvn spring-boot:run`
