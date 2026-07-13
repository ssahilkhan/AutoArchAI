<div align="center">

# AutoArchAI

### Intelligent Software Architecture Recommendation System

**Using Hybrid AI and Rule-Based Reasoning**

---

![Version](https://img.shields.io/badge/version-10.10.0-blue)
![Java](https://img.shields.io/badge/Java-21-red)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4-green)
![React](https://img.shields.io/badge/React-19-cyan)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![License](https://img.shields.io/badge/License-Apache_2.0-green)

[Documentation](docs/) | [API Docs](http://localhost:8080/swagger-ui.html) | [Changelog](CHANGELOG.md)

</div>

---

## Overview

AutoArchAI is a research-grade full-stack platform that analyzes software requirements from SRS documents and recommends optimal architectures. It combines deterministic NLP parsing, AI-powered reasoning, and rule-based engineering to deliver end-to-end architecture analysis.

### What It Does

1. **Upload** an SRS document (PDF, DOCX, TXT)
2. **Extract** requirements using deterministic NLP (RIM)
3. **Reason** about requirements with AI (HRRE)
4. **Generate** architecture decisions (ESADE)
5. **Build** an architecture model (IAME)
6. **Recommend** technology stack (ITRE)
7. **Validate** architecture compliance (AVCE)
8. **Evaluate** quality across 14 dimensions (AQIE)

---

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        Frontend (React)                         │
│  Dashboard │ Projects │ Pipeline │ Results │ Studio │ Export    │
└────────────────────────────┬────────────────────────────────────┘
                             │ REST API (JWT)
┌────────────────────────────┴────────────────────────────────────┐
│                    Backend (Spring Boot)                        │
│                                                                 │
│  ┌─────┐  ┌──────┐  ┌──────┐  ┌─────┐  ┌─────┐  ┌─────┐     │
│  │ RIM │→ │ HRRE │→ │ ESADE│→ │ IAME│→ │ AVCE│→ │ AQIE│     │
│  └─────┘  └──────┘  └──────┘  └─────┘  └─────┘  └─────┘     │
│              ↑                   │        ┌─────┐              │
│              │                   └───────→│ ITRE│              │
│              └────────────────────────────└─────┘              │
│                                                                 │
│  Modules: RIM, HRRE, ESADE, IAME, ITRE, AVCE, AQIE           │
└────────────────────────────┬────────────────────────────────────┘
                             │
┌────────────────────────────┴────────────────────────────────────┐
│                     PostgreSQL 16 + Flyway                      │
└─────────────────────────────────────────────────────────────────┘
```

---

## Features

### Core Platform
- **Full-Stack Web Application** — React 19 frontend with Spring Boot 3 backend
- **JWT Authentication** — Secure login with access/refresh token rotation
- **Project Workspace** — Create, manage, and track architecture projects
- **Document Management** — Upload, version, and manage SRS documents

### AI Pipeline (7 Stages)
- **RIM** — Deterministic requirement extraction from PDF/DOCX/TXT
- **HRRE** — AI-powered requirement reasoning with explainability
- **ESADE** — Architecture decision generation with conflict resolution
- **IAME** — Architecture model builder with graph visualization
- **ITRE** — Technology stack recommendations with alternatives
- **AVCE** — Compliance validation (SOLID, DRY, KISS, Clean Architecture)
- **AQIE** — Quality evaluation across 14 dimensions

### Frontend
- **Interactive Architecture Studio** — Graph visualization with React Flow
- **Executive Dashboard** — AI-generated insights and quality overview
- **Export Center** — Download reports in JSON, YAML, Markdown, HTML
- **Results Browser** — Tabbed views for all analysis results
- **Dark/Light Theme** — System-aware theme switching

---

## Screenshots

<!-- Add screenshots to the assets/ directory -->

| Screenshot | Description |
|-----------|-------------|
| `assets/screenshot-dashboard.png` | Main dashboard with project overview |
| `assets/screenshot-pipeline.png` | AI pipeline execution with stage progress |
| `assets/screenshot-results.png` | Results center with tabbed analysis views |
| `assets/screenshot-studio.png` | Interactive architecture visualization |
| `assets/screenshot-executive.png` | Executive dashboard with AI insights |
| `assets/screenshot-export.png` | Export center with format options |

---

## Technology Stack

### Backend

| Category | Technology |
|----------|-----------|
| Language | Java 21 (LTS) |
| Framework | Spring Boot 3.4 |
| Build | Maven 3.9+ |
| Database | PostgreSQL 16 |
| Migrations | Flyway (10 scripts) |
| Auth | JJWT 0.12 (HS256) |
| API Docs | Springdoc OpenAPI |
| PDF | Apache PDFBox 3.x |
| Office | Apache POI 5.x |
| Mapping | MapStruct 1.6 |
| Testing | JUnit 5, Mockito, Testcontainers |

### Frontend

| Category | Technology |
|----------|-----------|
| Language | TypeScript 6.0 |
| Framework | React 19 |
| Build | Vite 8 |
| Routing | React Router v7 |
| State | Zustand + TanStack Query |
| Styling | Tailwind CSS v4 |
| Visualization | React Flow (xyflow) |
| Forms | React Hook Form |
| HTTP | Axios with JWT interceptors |

---

## Getting Started

### Prerequisites

- Java 21 (LTS)
- Maven 3.9+
- Node.js 20+
- Docker & Docker Compose (recommended)

### Quick Start with Docker

```bash
git clone https://github.com/ssahilkhan/AutoArchAI.git
cd AutoArchAI

# Start PostgreSQL
docker run -d --name autoarchai-db \
  -e POSTGRES_DB=autoarchai \
  -e POSTGRES_USER=autoarchai \
  -e POSTGRES_PASSWORD=autoarchai \
  -p 5432:5432 \
  postgres:16-alpine

# Start backend
mvn spring-boot:run

# Start frontend (separate terminal)
cd frontend
npm install
npm run dev
```

The application will be available at:
- **Frontend**: http://localhost:5173
- **Backend**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Health Check**: http://localhost:8080/health

### Docker Compose (Full Stack)

```bash
docker-compose up -d
```

### Running Tests

```bash
# Backend
mvn test

# Frontend
cd frontend
npm run build
```

---

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login with credentials |
| POST | `/api/auth/refresh` | Refresh access token |
| POST | `/api/auth/logout` | Logout and revoke tokens |

### Projects
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/projects` | Create project |
| GET | `/api/projects` | List all projects |
| GET | `/api/projects/{id}` | Get project details |
| PUT | `/api/projects/{id}` | Update project |
| DELETE | `/api/projects/{id}` | Delete project |

### Documents
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/projects/{id}/documents` | Upload document |
| GET | `/api/projects/{id}/documents` | List documents |
| GET | `/api/projects/{id}/documents/{docId}/download` | Download document |
| DELETE | `/api/projects/{id}/documents/{docId}` | Delete document |

### Pipeline (7 Modules)
| Module | Endpoints | Description |
|--------|-----------|-------------|
| RIM | 7 endpoints | Requirement extraction |
| HRRE | 8 endpoints | AI requirement reasoning |
| ESADE | 6 endpoints | Architecture decisions |
| IAME | 10 endpoints | Architecture modeling |
| ITRE | 7 endpoints | Technology recommendations |
| AVCE | 10 endpoints | Validation & compliance |
| AQIE | 6 endpoints | Quality evaluation |

**Total: ~68 API endpoints**

---

## Project Structure

```
AutoArchAI/
├── frontend/                     # React frontend
│   ├── src/
│   │   ├── api/                  # API client
│   │   ├── components/           # UI components
│   │   │   ├── dashboard/        # Dashboard widgets
│   │   │   ├── export/           # Export components
│   │   │   ├── pipeline/         # Pipeline runner
│   │   │   ├── results/          # Result tabs
│   │   │   ├── ui/               # Core UI (Button, Card, etc.)
│   │   │   └── visualization/    # Architecture graph viewer
│   │   ├── hooks/                # React hooks
│   │   ├── layouts/              # App shell, sidebar, header
│   │   ├── pages/                # 18 page components
│   │   ├── store/                # Zustand stores
│   │   └── types/                # TypeScript types
│   └── package.json
├── src/                          # Spring Boot backend
│   ├── main/java/com/autoarchai/
│   │   ├── config/               # Spring configuration
│   │   ├── controller/           # REST controllers
│   │   ├── service/              # Business logic
│   │   ├── repository/           # Data access
│   │   ├── entity/               # JPA entities
│   │   ├── security/             # JWT auth
│   │   ├── reasoning/            # HRRE module
│   │   ├── decision/             # ESADE module
│   │   ├── model/                # IAME module
│   │   ├── itre/                 # ITRE module
│   │   ├── avce/                 # AVCE module
│   │   └── aqie/                 # AQIE module
│   └── main/resources/
│       ├── application.yml
│       └── db/migration/         # Flyway (V1-V10)
├── docs/                         # Documentation
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

---

## Version History

| Version | Date | Milestone |
|---------|------|-----------|
| v1.0.0 | Jul 10, 2026 | Auth, Projects, Security |
| v2.0.0 | Jul 10, 2026 | Document Pipeline |
| v3.0.0 | Jul 10, 2026 | Requirement Intelligence (RIM) |
| v4.0.0 | Jul 11, 2026 | AI Reasoning (HRRE) |
| v5.0.0 | Jul 11, 2026 | Architecture Decisions (ESADE) |
| v6.0.0 | Jul 11, 2026 | Architecture Modeling (IAME) |
| v7.0.0 | Jul 11, 2026 | Technology Recommendations (ITRE) |
| v7.1.0 | Jul 11, 2026 | Architecture Refactoring |
| v8.0.0 | Jul 11, 2026 | Validation & Compliance (AVCE) |
| v8.1.0 | Jul 11, 2026 | Platform Stabilization |
| v9.0.0 | Jul 12, 2026 | Quality Intelligence (AQIE) |
| v10.0.0–v10.9.0 | Jul 12–13, 2026 | Full-Stack Application |
| **v10.10.0** | **Jul 13, 2026** | **Final Release** |

---

## Future Roadmap

| Version | Module | Status |
|---------|--------|--------|
| v11.0.0 | Research Dashboard | Planned |
| v12.0.0 | Performance Optimization | Planned |
| v13.0.0 | Production Deployment | Planned |
| v14.0.0 | IEEE Publication Package | Planned |

---

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `SERVER_PORT` | `8080` | Application port |
| `DB_URL` | `jdbc:postgresql://localhost:5432/autoarchai` | Database URL |
| `DB_USERNAME` | `autoarchai` | Database username |
| `DB_PASSWORD` | `autoarchai` | Database password |
| `SPRING_PROFILES_ACTIVE` | `dev` | Active Spring profile |
| `JWT_ACCESS_SECRET` | (default) | JWT access token secret |
| `JWT_REFRESH_SECRET` | (default) | JWT refresh token secret |
| `OPENROUTER_API_KEY` | (none) | OpenRouter AI API key |

---

## Contributors

**Sahil Khan** — [GitHub](https://github.com/ssahilkhan)

---

## License

This project is licensed under the Apache License 2.0 — see the [LICENSE](LICENSE) file for details.

---

<div align="center">

**Built with precision. Engineered for production.**

AutoArchAI v10.10.0

</div>
