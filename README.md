# AutoArchAI

Intelligent Software Architecture Recommendation System using Hybrid AI and Rule-Based Reasoning.

## Purpose

AutoArchAI is a full-stack platform that automates the process of analyzing software architecture from natural language requirements. It ingests documents (PDF, DOCX, TXT), extracts requirements using AI, and generates a complete architecture model including components, relationships, technology recommendations, quality assessments, and validation reports.

## What It Does

- **Document Ingestion**: Upload and parse supported file types (PDF, DOCX, TXT) with automatic metadata extraction
- **AI-Powered Reasoning**: Multi-stage pipeline that performs requirement analysis, ambiguity detection, conflict resolution, and architecture generation
- **Architecture Modeling**: Build structured architecture models with elements (services, databases, APIs) and relationships
- **Technology Recommendations**: Intelligent technology selection based on architecture model with alternatives and trade-offs
- **Quality Assessment**: 14-dimensional quality scoring covering maintainability, security, performance, and scalability
- **Visualization**: Interactive architecture graph visualization using React Flow
- **Executive Dashboard**: Single-page summary of project status, architecture, quality, and AI insights
- **Export & Reporting**: Multi-format downloads (JSON, YAML, Markdown, HTML) for all generated artifacts

## Current Features (v10.8)

| Feature | Description |
|---------|-------------|
| **Authentication** | Register, login, JWT-based persistent login with token refresh |
| **Document Management** | Upload, validate, and manage PDF/DOCX/TXT documents with SHA-256 deduplication |
| **AI Pipeline** | 7 sequential stages: RIM → HRRE → ESADE → IAME → ITRE → AVCE → AQIE |
| **Requirements Center** | Searchable and filterable requirements by type, section, keyword, and relationship |
| **Architecture Studio** | Interactive graph visualization with Component, Layer, Relationship, and Dependency views |
| **Executive Dashboard** | Project summary, architecture overview, quality summary, validation summary, technology summary, AI executive summary |
| **Results Center** | Browse all pipeline artifacts (requirements, decisions, architecture, technology, validation, quality) |
| **Export Center** | One-click downloads in multiple formats for architecture model, validation report, quality report, and technology recommendations |
| **Accessibility** | ARIA labels, focus indicators, consistent error and empty states |
| **Code Splitting** | All 18 pages lazy-loaded via React.lazy() + Suspense |

## Technology Stack

### Backend (Java 21)

- **Spring Boot** with RESTful API (50+ endpoints across 7 modules)
- **Spring Data JPA** with Hibernate for database access
- **JWT Authentication** with custom user details and authentication filter
- **Lombok** for boilerplate reduction
- **SLF4J + Logback** for logging
- **Containerized** with Docker-ready configuration

### Frontend (React 19 + TypeScript 6)

- **React 19** with TypeScript 6
- **Vite 8** (dev server + production bundler)
- **Tailwind CSS 4** (utility-first styling)
- **TanStack Query 5** (server state management)
- **Zustand 5** (client state management)
- **React Router 7** (client-side routing)
- **React Hook Form 7** (form handling)
- **Recharts 3** (data visualization)
- **Heroicons** (icon system)
- **Oxlint** (linting)
- **Vite plugins**: @tailwindcss/vite, @vitejs/plugin-react

### Architecture

```
backend/
  src/main/java/com/autoarchai/     # Java Spring Boot application
    ├── avce/                       # Architecture Validation & Compliance Engine
    ├── decision/                   # Decision engine and rule engine
    ├── itre/                       # Intelligent Technology Recommendation Engine
    ├── parser/                     # Document parsing and requirement extraction
    ├── reasoning/                  # AI reasoning and prompt engineering
    ├── repository/                 # Spring Data JPA repositories
    ├── service/                    # Business logic services
    └── security/                   # JWT authentication and authorization

frontend/
  src/                              # React TypeScript source
    ├── api/                        # Axios client, API modules per domain
    ├── assets/                     # Static assets (images, fonts)
    ├── components/                 # UI components (layout, theme)
    ├── config/                     # App constants, environment config
    ├── features/                   # Feature modules (auth)
    ├── hooks/                      # Shared custom hooks
    ├── layouts/                    # AppShell, Sidebar, Header, AuthLayout
    ├── pages/                      # Route-level page components
    ├── routes/                     # Route definitions (ProtectedRoute)
    ├── store/                      # Zustand stores (auth, theme)
    ├── styles/                     # Additional style utilities
    ├── types/                      # Shared TypeScript types
    ├── utils/                      # cn(), formatDate(), etc.
    ├── App.tsx                     # Root component with all routes
    ├── index.css                   # Tailwind directives + theme tokens
    └── main.tsx                    # Entry point (QueryClient, BrowserRouter)
```

## Installation

### Prerequisites

- Java 21 JDK
- Node.js 20+ + npm 10+
- PostgreSQL or H2 database
- Backend running on `http://localhost:8080`
- Frontend running on `http://localhost:3000`

### Backend Setup

```bash
# Navigate to project root
cd autoarchai

# Compile and run (requires Maven)
# or use: ./mvnw spring-boot:run
```

### Frontend Setup

```bash
cd frontend
npm install
```

## Local Development

### Start Backend

```bash
cd D:/Projects/AI-ML/AutoArchAI
# Using Maven wrapper:
./mvnw spring-boot:run
# or: mvn spring-boot:run
```

The backend will start on `http://localhost:8080`.

### Start Frontend

```bash
cd frontend
npm run dev
```

The frontend will open at `http://localhost:3000`. API requests are proxied to `http://localhost:8080/api/*`.

### Development Workflow

1. Start the backend server
2. Start the frontend development server
3. Access the web interface at `http://localhost:3000`
4. Register a new account or login with existing credentials
5. Upload documents (PDF, DOCX, TXT) via the Documents page
6. Click "Analyze" to execute the AI pipeline
7. Monitor pipeline progress in real-time
8. View results in the Results Center, Executive Dashboard, or export reports

## Environment Variable Setup

The frontend uses Vite's proxy for API calls during development, so no environment variables are required for local development.

For production deployment, configure a reverse proxy (Nginx, Caddy) to route `/api` requests to the backend.

**No `.env` files are required for local development.** However, if needed, create `.env.example` with placeholder variable names only (never commit actual secrets).

## How to Run the Application

### Full-Stack Development

```bash
# 1. Start backend (from project root)
cd D:/Projects/AI-ML/AutoArchAI
./mvnw spring-boot:run

# 2. Start frontend (from frontend directory)
cd frontend
npm run dev
```

### Production Build

```bash
# Build frontend
cd frontend
npm run build

# Output goes to frontend/dist/
```

### API Endpoints

The backend exposes 50+ endpoints across 7 modules:

| Module | Base Path | Purpose |
|--------|-----------|---------|
| Auth | `/api/auth` | Registration, login, token refresh |
| Documents | `/api/documents` | Document upload and management |
| Requirements | `/api/requirements` | Requirement extraction |
| Decisions | `/api/decisions` | Architecture decision records |
| Architecture | `/api/architecture` | Element/relationship modeling |
| Technology | `/api/technology` | Technology recommendations |
| Validation | `/api/validation` | Architecture validation |
| Quality | `/api/quality` | Quality assessment |

### Authentication Flow

1. **Register**: Create account with first name, last name, email, password (min 8 chars)
2. **Login**: Authenticate with email/password, receive JWT access + refresh tokens
3. **Persistent Login**: Tokens stored in localStorage; user profile hydrated on page load via `GET /api/users/me`
4. **Token Refresh**: Automatic token refresh on 401 responses via Axios interceptor
5. **Logout**: Clear tokens and redirect to login

### Pipeline Stages (Sequential)

The pipeline executes 7 backend stages in order. Each stage depends on the previous:

| # | Stage | API Endpoint | Description |
|---|-------|-------------|-------------|
| 1 | **RIM** | `POST /api/documents/{documentId}/parse` | Parse document into requirements, sections, keywords |
| 2 | **HRRE** | `POST /api/projects/{id}/documents/{docId}/reason` | AI reasoning: find ambiguities, conflicts, gaps |
| 3 | **ESADE** | `POST /api/projects/{id}/decisions` | Generate architecture decisions |
| 4 | **IAME** | `POST /api/projects/{id}/architecture-model` | Build architecture model (nodes + edges) |
| 5 | **ITRE** | `POST /api/projects/{id}/technology-recommendations` | Recommend technologies |
| 6 | **AVCE** | `POST /api/projects/{id}/validate?modelId={uuid}` | Validate architecture (needs model ID) |
| 7 | **AQIE** | `POST /api/projects/{id}/quality?validationReportId={uuid}` | Quality assessment (needs validation report ID) |

## Testing

### Backend Tests

```bash
cd D:/Projects/AI-ML/AutoArchAI
./mvnw test
```

250 tests across 44 test files with 0 failures, 0 errors, 0 skipped.

### Frontend Tests

```bash
cd frontend
npm run test  # or relevant test command
```

## Build Commands

### Frontend

| Command | Description |
|---------|-------------|
| `npm run dev` | Start Vite dev server on port 3000 |
| `npm run build` | TypeScript check + production build |
| `npm run preview` | Preview production build locally |
| `npm run lint` | Run Oxlint on `src/` |
| `npm run format` | Format all source files with Prettier |

### Backend

| Command | Description |
|---------|-------------|
| `./mvnw test` | Run all backend tests |
| `./mvnw compile` | Compile Java source code |

## Integration Setup

### Backend-Frontend Integration

The frontend communicates with the AutoArchAI Spring Boot backend via REST API:

- **Development**: Vite proxies `/api/*` to `http://localhost:8080/api/*`
- **Production**: Configure reverse proxy to route `/api` requests to the backend

### API Proxy Configuration (vite.config.ts)

The Vite development config includes:

```typescript
// proxy settings proxy: { '/api': { target: 'http://localhost:8080', changeOrigin: true } }
```

This ensures all `/api/*` requests from the frontend are forwarded to the backend during development.

## Current Implementation Status

- **v10.8.0** - Product Polish (accessibility, code splitting, consistency)
- **All 7 pipeline stages** implemented and tested
- **250 tests** passing across backend and frontend
- **50+ API endpoints** implemented and documented
- **Interactive architecture visualization** fully functional
- **Executive dashboard** with all summary sections
- **Multi-format export** (JSON, YAML, Markdown, HTML)
- **Authentication** with JWT, registration, and login
- **Document management** with upload, validation, and deduplication

## Known Limitations & Pending Work

- Real-time collaboration features not yet implemented (planned for v11.0)
- Some edge cases in requirement parsing for highly technical documents
- Offline/standalone mode not supported (requires backend connection)
- Docker production deployment configuration needs setup
- Unit test coverage could be expanded for newer modules
- Some PDF parsing limitations with complex layouts
- Technology recommendation alternatives could be expanded

## Release History

| Version | Description |
|---------|-------------|
| v10.0.0 | Interactive Architecture Studio |
| v10.1.0 - v10.7.0 | Sequential feature additions (Authentication through Export Center) |
| v10.8.0 | Product Polish (accessibility, code splitting, consistent UX) |

## License

This project is licensed under the [MIT License](LICENSE) — see the [LICENSE](LICENSE) file for details.