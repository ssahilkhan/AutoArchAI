# AutoArchAI

**Intelligent Software Architecture Recommendation System using Hybrid AI and Rule-Based Reasoning**

## Project Overview

AutoArchAI is a research-grade full-stack platform that recommends software architectures by combining AI-driven analysis with rule-based reasoning. It analyzes project requirements, constraints, and patterns to suggest optimal architectural decisions.

### Frontend Stack

| Category       | Technology                                  |
| -------------- | ------------------------------------------- |
| Framework      | React 19 + TypeScript                       |
| Build Tool     | Vite 8                                      |
| State          | Zustand + TanStack React Query               |
| Routing        | React Router v7                             |
| Styling        | Tailwind CSS v4                             |
| Visualization  | React Flow (xyflow)                         |
| Forms          | React Hook Form                             |
| HTTP Client    | Axios with JWT interceptors                 |

### Current Platform Pipeline

```
SRS (Document Upload)
 │
 ▼
RIM (Requirement Intelligence Module) v3.0
 │
 ▼
HRRE (Hybrid Requirement Reasoning Engine) v4.0
 │
 ▼
ESADE (Enterprise Software Architecture Decision Engine) v5.0
 │
 ▼
IAME (Intelligent Architecture Modeling Engine) v6.0
 │
 ▼
ITRE (Intelligent Technology Recommendation Engine) v7.0
 │
 ▼
AVCE (Architecture Validation & Compliance Engine) v8.0.0
 │
 ▼
AQIE (Architecture Quality Intelligence Engine) v9.0.0
```

### Requirement Intelligence Module (RIM) v3.0

RIM is a deterministic, AI-free module that extracts, classifies, and analyzes software requirements from uploaded documents (PDF, DOCX, TXT).

#### Parser Architecture

1. **Text Extraction** - Extracts plain text from PDF (PDFBox), DOCX (POI), or TXT files
2. **Section Detection** - Identifies document hierarchy (numbered sections 1, 1.1, 2.1.3; Roman numerals; headings; appendices)
3. **Requirement Detection** - Configurable keyword dictionary matching requirement indicators (shall, must, should, may, etc.)
4. **Classification** - Rule-based classifier: FUNCTIONAL, NON_FUNCTIONAL, BUSINESS_RULE, CONSTRAINT, INPUT, OUTPUT, EXTERNAL_SYSTEM, GLOSSARY, REFERENCE, ASSUMPTION
5. **Identifier Generation** - Stable IDs (FR-001, NFR-001, BR-001, etc.) that remain consistent across reprocessing
6. **Relationship Building** - Detects USES, DEPENDS_ON, and RELATED_TO relationships between requirements
7. **Keyword Extraction** - TF-based weighted keyword extraction with stop word filtering
8. **Confidence Scoring** - Multi-factor algorithm evaluating sentence structure, keyword strength, section consistency, and requirement indicators

#### Classification Rules

| Type | Indicators |
|------|-----------|
| CONSTRAINT | must not, shall not, cannot, prohibited |
| BUSINESS_RULE | if...then patterns |
| FUNCTIONAL | shall/will + action verb (create, generate, process, etc.) |
| NON_FUNCTIONAL | should, section title (Performance, Security, etc.) |
| OUTPUT | display, output, generate, produce, send, render |
| INPUT | input, provide, enter, submit, upload, receive |
| EXTERNAL_SYSTEM | external system, interface with, integrate with |
| REFERENCE | see section, as defined in, refer to |
| GLOSSARY | definition:, glossary section, "is defined as" |
| UNKNOWN | Fallback when no rules match |

#### Performance

- Parses 100-page SRS documents in under 10 seconds
- Deterministic and fully reproducible output
- No AI, LLM, or ML dependencies

#### API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/projects/{projectId}/requirements` | All requirements in a project |
| GET | `/api/requirements/{id}` | Single requirement details |
| GET | `/api/documents/{documentId}/sections` | Detected document sections |
| GET | `/api/documents/{documentId}/relationships` | Requirement relationships |
| GET | `/api/documents/{documentId}/keywords` | Extracted weighted keywords |
| POST | `/api/documents/{documentId}/parse` | Trigger parsing (repeatable) |
| DELETE | `/api/documents/{documentId}/requirements` | Clear parsed data |

### Architecture Validation & Compliance Engine (AVCE) v8.0.0

AVCE validates architecture models against engineering principles, detects design smells, assesses risks, analyzes requirement coverage, and verifies technology compatibility.

#### Capabilities

- **Compliance Engine** - Evaluates 10 engineering principles (SOLID, DRY, KISS, SOC, Clean Architecture)
- **Smell Detector** - Detects 12 architecture smell types (God Component, Circular Dependency, High Coupling, etc.)
- **Risk Assessor** - Assesses 8 risk categories (Performance, Scalability, Security, Availability, etc.)
- **Coverage Analyzer** - Traces requirement coverage across decisions, elements, and technologies
- **Technology Validator** - Pairwise compatibility checking for technology stacks
- **End-to-End Traceability** - Links findings to requirements, decisions, elements, and recommendations
- **Validation Runs** - Full lifecycle tracking of validation executions
- **Rule Categories** - Classification of findings by domain concern (Architecture, Security, Performance, etc.)

#### Compliance Rules (11 rules)

| Rule | Principle | Category | Severity |
|------|-----------|----------|----------|
| SRP-001 | Single Responsibility | ARCHITECTURE | HIGH |
| OCP-001 | Open/Closed (Abstractions) | ARCHITECTURE | MEDIUM |
| OCP-002 | Open/Closed (Modification) | ARCHITECTURE | MEDIUM |
| DIP-001 | Dependency Inversion | ARCHITECTURE | HIGH |
| ISP-001 | Interface Segregation | ARCHITECTURE | MEDIUM |
| LSP-001 | Liskov Substitution | ARCHITECTURE | HIGH |
| DRY-001 | DRY (Duplicate Names) | MAINTAINABILITY | MEDIUM |
| KISS-001 | KISS (Excessive Deps) | MAINTAINABILITY | MEDIUM |
| SOC-001 | Separation of Concerns | ARCHITECTURE | MEDIUM |
| CA-001 | Clean Architecture Layers | ARCHITECTURE | HIGH |
| SOLID-001 | SOLID Overall Score | COMPLIANCE | HIGH |

#### API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/projects/{id}/validate` | Run full validation |
| GET | `/api/projects/{id}/validation` | Get latest report |
| GET | `/api/projects/{id}/validation/report` | Report history |
| GET | `/api/projects/{id}/validation/risks` | Risk assessments |
| GET | `/api/projects/{id}/validation/compliance` | Compliance scores |
| GET | `/api/projects/{id}/validation/smells` | Architecture smells |
| GET | `/api/projects/{id}/validation/coverage` | Requirement coverage |
| GET | `/api/projects/{id}/validation/export` | Export report (JSON/YAML/Markdown/HTML) |
| GET | `/api/projects/{id}/validation/runs` | Validation run history |
| GET | `/api/projects/{id}/validation/runs/latest` | Latest validation run |

### Architecture Quality Intelligence Engine (AQIE) v9.0.0

AQIE provides deterministic quality evaluation across 14 dimensions, technical debt tracking, and actionable improvement recommendations.

#### Capabilities

- **Scoring Engine** - 14 quality dimensions with configurable weights (Maintainability, Scalability, Reliability, Security, Performance, Availability, Modularity, Coupling, Cohesion, Complexity, Technical Debt, Deployment Readiness, Extensibility, Testability)
- **Technical Debt Engine** - 6 debt categories (Architecture, Code, Technology, Security, Performance, Maintainability) with severity, impact, and effort estimation
- **Recommendation Engine** - Rule-based prioritized quality improvement recommendations
- **Report Generator** - Multi-format reports (JSON, YAML, Markdown, HTML) with color-coded scores
- **Historical Storage** - Append-only evaluation history for trend analysis
- **Deterministic Scoring** - 100% reproducible, no AI dependency in scoring
- **Prometheus Metrics** - Operational visibility via AqieMetrics

#### Quality Dimensions (14)

| Dimension | Description |
|-----------|-------------|
| MAINTAINABILITY | Ability to modify, extend, and understand the architecture |
| SCALABILITY | Ability to handle increasing load and growth |
| RELIABILITY | Consistency and dependability of the architecture |
| SECURITY | Protection against threats and vulnerabilities |
| PERFORMANCE_READINESS | Architecture suitability for performance requirements |
| AVAILABILITY | Uptime and fault tolerance capabilities |
| MODULARITY | Degree of component independence and encapsulation |
| COUPLING | Degree of interdependency between components |
| COHESION | Degree of focus and responsibility within components |
| COMPLEXITY | Structural and cognitive complexity of the architecture |
| TECHNICAL_DEBT | Accumulated cost of shortcuts and suboptimal decisions |
| DEPLOYMENT_READINESS | Suitability for deployment and operations |
| EXTENSIBILITY | Ease of adding new features and capabilities |
| TESTABILITY | Ease of testing the architecture effectively |

#### Technical Debt Categories (6)

| Category | Description |
|----------|-------------|
| ARCHITECTURE | Structural design issues |
| CODE | Code quality issues (god components, duplicates, low cohesion) |
| TECHNOLOGY | Technology stack incompatibilities |
| SECURITY | Security vulnerabilities and risks |
| PERFORMANCE | Performance risks and findings |
| MAINTAINABILITY | Low compliance scores |

#### API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/projects/{id}/quality` | Trigger quality evaluation |
| GET | `/api/projects/{id}/quality` | Get latest evaluation |
| GET | `/api/projects/{id}/quality/history` | Get evaluation history |
| GET | `/api/projects/{id}/quality/report` | Generate quality report (JSON/YAML/Markdown/HTML) |
| GET | `/api/projects/{id}/quality/recommendations` | Get recommendations |
| GET | `/api/projects/{id}/quality/metrics` | Get aggregated metrics |

## Technology Stack

| Category       | Technology                                  |
| -------------- | ------------------------------------------- |
| Language       | Java 21 (LTS)                               |
| Framework      | Spring Boot 3.x                             |
| Build Tool     | Maven 3.9+                                  |
| Database       | PostgreSQL 16+                              |
| Migrations     | Flyway                                      |
| API Docs       | Springdoc OpenAPI (Swagger UI)              |
| Container      | Docker & Docker Compose                     |
| Testing        | JUnit 5, Mockito, Testcontainers            |
| PDF Processing | Apache PDFBox 3.x                           |
| Office Docs    | Apache POI 5.x                              |
| Mapping        | MapStruct                                   |
| Requirement Parsing | RIM (Requirement Intelligence Module)   |

## Folder Structure

```
AutoArchAI/
├── frontend/                    # React frontend application
│   ├── src/
│   │   ├── api/                 # API client and endpoint definitions
│   │   ├── components/          # Reusable UI components
│   │   │   ├── dashboard/       # Dashboard widgets (ProgressRing, MetricTile, etc.)
│   │   │   ├── export/          # Export components (ExportCard, HistoryTable, etc.)
│   │   │   ├── layout/          # Breadcrumbs, NotificationArea
│   │   │   ├── pipeline/        # Pipeline runner and stage components
│   │   │   ├── results/         # Result tab components (Requirements, Decisions, etc.)
│   │   │   ├── ui/              # Core UI (Button, Card, Modal, Loader, etc.)
│   │   │   └── visualization/   # Architecture graph viewer components
│   │   ├── config/              # Constants and configuration
│   │   ├── features/            # Feature-specific modules (auth)
│   │   ├── hooks/               # Custom React hooks
│   │   ├── layouts/             # AppShell, Sidebar, Header, AuthLayout
│   │   ├── pages/               # Page components (18 protected pages)
│   │   ├── routes/              # Route guards (ProtectedRoute)
│   │   ├── store/               # Zustand stores (auth, theme)
│   │   ├── types/               # TypeScript type definitions
│   │   └── utils/               # Utility functions
│   ├── package.json
│   └── vite.config.ts
├── src/
│   ├── main/
│   │   ├── java/com/autoarchai/
│   │   │   ├── config/          # Spring configuration classes
│   │   │   ├── common/          # Common utilities & API response
│   │   │   ├── exception/       # Global exception handling
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── security/        # JWT authentication & authorization
│   │   │   ├── service/         # Business logic layer
│   │   │   ├── repository/      # Data access layer
│   │   │   ├── entity/          # JPA entities
│   │   │   ├── dto/             # Data transfer objects
│   │   │   ├── mapper/          # MapStruct mappers
│   │   │   ├── reasoning/       # HRRE module
│   │   │   ├── decision/        # ESADE module
│   │   │   ├── model/           # IAME module
│   │   │   ├── itre/            # ITRE module
│   │   │   ├── avce/            # AVCE module
│   │   │   ├── aqie/            # AQIE module
│   │   │   └── AutoArchAiApplication.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       ├── logback-spring.xml
│   │       └── db/migration/    # Flyway migrations (V1-V10)
│   └── test/java/com/autoarchai/
├── docs/                        # Research documentation
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Prerequisites

- Java 21 (LTS)
- Maven 3.9+
- Docker & Docker Compose
- PostgreSQL 16+ (optional, use Docker instead)

## Setup Guide

### 1. Clone the Repository

```bash
git clone <repository-url>
cd AutoArchAI
```

### 2. Build the Project

```bash
mvn clean package -DskipTests
```

### 3. Run with Docker (Recommended)

```bash
docker-compose up -d
```

The application will be available at `http://localhost:8080`.

### 4. Run Locally

Start a PostgreSQL instance (via Docker):

```bash
docker run -d \
  --name autoarchai-db \
  -e POSTGRES_DB=autoarchai \
  -e POSTGRES_USER=autoarchai \
  -e POSTGRES_PASSWORD=autoarchai \
  -p 5432:5432 \
  postgres:16-alpine
```

Run the application:

```bash
mvn spring-boot:run
```

## Health Check

```
GET /health
```

Response:
```json
{
  "status": "UP",
  "project": "AutoArchAI",
  "version": "10.9.0"
}
```

## API Documentation (Swagger)

Once the application is running, access Swagger UI at:

```
http://localhost:8080/swagger-ui.html
```

API docs available at:

```
http://localhost:8080/api-docs
```

## Docker Instructions

### Build Docker Image

```bash
docker build -t autoarchai:latest .
```

### Run with Docker Compose

```bash
docker-compose up -d
```

### Stop Services

```bash
docker-compose down
```

### Remove Volumes (Wipes Database)

```bash
docker-compose down -v
```

## Development

### Frontend Development

```bash
cd frontend
npm install
npm run dev        # Start dev server at http://localhost:5173
npm run build      # Production build (TypeScript + Vite)
npm run lint       # Run ESLint
npm run format     # Format with Prettier
```

### Backend Development

```bash
mvn spring-boot:run              # Start backend at http://localhost:8080
mvn test                         # Run all tests
mvn package -DskipTests          # Build fat JAR
```

### Active Profile

Default profile is `dev`. Switch using:

```bash
export SPRING_PROFILES_ACTIVE=prod
```

### Environment Variables

| Variable             | Default       | Description            |
| -------------------- | ------------- | ---------------------- |
| `SERVER_PORT`        | `8080`        | Application port       |
| `DB_URL`             | `jdbc:postgresql://localhost:5432/autoarchai` | Database URL |
| `DB_USERNAME`        | `autoarchai`  | Database username      |
| `DB_PASSWORD`        | `autoarchai`  | Database password      |
| `SPRING_PROFILES_ACTIVE` | `dev`    | Active Spring profile  |
| `LOG_LEVEL_ROOT`     | `INFO`        | Root log level         |
| `LOG_LEVEL_APP`      | `DEBUG`       | Application log level  |

## License

Apache 2.0
