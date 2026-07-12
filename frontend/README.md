# AutoArchAI Web Studio

A modern web interface for the AutoArchAI intelligent architecture platform. Register, log in, manage projects, and run the AI pipeline through an interactive dashboard.

## Tech Stack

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

## Folder Structure

```
frontend/
├── src/
│   ├── api/                # Axios client, API modules per domain
│   ├── assets/             # Static assets (images, fonts)
│   ├── components/
│   │   ├── layout/         # Breadcrumbs, etc.
│   │   └── ui/             # Button, Card, Modal, Toast, etc.
│   ├── config/             # App constants, environment config
│   ├── features/
│   │   └── auth/           # Login/Register pages + auth API
│   ├── hooks/              # Shared custom hooks
│   ├── layouts/            # AppShell, Sidebar, Header, AuthLayout
│   ├── pages/              # Route-level page components
│   ├── routes/             # Route definitions (ProtectedRoute)
│   ├── store/              # Zustand stores (auth, theme)
│   ├── styles/             # Additional style utilities
│   ├── types/              # Shared TypeScript types
│   ├── utils/              # cn(), formatDate(), etc.
│   ├── App.tsx             # Root component with all routes
│   ├── index.css           # Tailwind directives + theme tokens
│   └── main.tsx            # Entry point (QueryClient, BrowserRouter)
├── public/                 # Static public assets
├── dist/                   # Production build output
├── index.html              # HTML entry point
├── vite.config.ts          # Vite config (proxy, aliases)
├── tsconfig.json           # TypeScript project references
└── package.json
```

## Getting Started

### Prerequisites

- Node.js 20+
- npm 10+
- AutoArchAI backend running on `http://localhost:8080`

### Install

```bash
cd frontend
npm install
```

### Development

```bash
npm run dev
```

Opens at `http://localhost:3000`. API requests are proxied to `http://localhost:8080`.

### Production Build

```bash
npm run build
npm run preview    # preview the production build locally
```

Output goes to `dist/`.

## Environment Variables

The frontend uses Vite's proxy for API calls during development, so no environment variables are required for local development.

For production deployment, configure a reverse proxy (Nginx, Caddy) to route `/api` requests to the backend.

## Available Scripts

| Command | Description |
|---------|-------------|
| `npm run dev` | Start Vite dev server on port 3000 |
| `npm run build` | TypeScript check + production build |
| `npm run preview` | Preview production build locally |
| `npm run lint` | Run Oxlint on `src/` |
| `npm run format` | Format all source files with Prettier |

## Backend Integration

The frontend communicates with the AutoArchAI Spring Boot backend via REST API.

**Development**: Vite proxies `/api/*` to `http://localhost:8080/api/*`.

**Production**: Configure your reverse proxy:

```nginx
location /api/ {
    proxy_pass http://backend:8080/api/;
}
```

### API Endpoints (Backend)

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

## Authentication Flow

1. **Register**: Create account with first name, last name, email, password (min 8 chars)
2. **Login**: Authenticate with email/password, receive JWT access + refresh tokens
3. **Persistent Login**: Tokens stored in localStorage; user profile hydrated on page load via `GET /api/users/me`
4. **Token Refresh**: Automatic token refresh on 401 responses via Axios interceptor
5. **Logout**: Clear tokens and redirect to login

### Protected Routes

All routes except `/login`, `/register`, and `/health` require authentication. Unauthenticated users are automatically redirected to `/login`.

## Document Management

Upload, view, download, and delete project documents through the Web Studio.

### Supported File Types

| Type | Extension | Max Size |
|------|-----------|----------|
| PDF | `.pdf` | 50 MB |
| Word Document | `.docx` | 50 MB |
| Plain Text | `.txt` | 50 MB |

### Upload Flow

1. Navigate to a project → click "Documents" in the sidebar
2. Drag & drop a file or click the upload zone to browse
3. File is validated (type, size) client-side before upload
4. Upload progress is displayed in real-time
5. Duplicate files (same SHA-256 checksum) are rejected with a 409 error
6. After upload, document metadata (page count, word count) is extracted server-side

### Document Actions

- **Download**: Click the download icon to save the latest version
- **Delete**: Click the delete icon → confirm → document and all versions removed

## AI Pipeline Execution

Run the full architecture analysis pipeline from the Web Studio.

### User Journey

1. **Login** → Dashboard
2. **Create/Open Project** → Project Detail
3. **Upload SRS** → Documents page
4. **Click "Analyze"** → Pipeline execution screen
5. **Watch stages execute** → Real-time progress
6. **View completion summary** → Results overview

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

### Stage Statuses

| Status | Description |
|--------|-------------|
| `waiting` | Not yet started, waiting for previous stages |
| `running` | Currently executing (animated spinner) |
| `completed` | Finished successfully (green check) |
| `failed` | Encountered an error (red X, stops pipeline) |

### Error Handling

- Pipeline stops immediately on stage failure
- Failed stage shows error message from the backend
- User can click **Retry Analysis** to restart from Stage 1
- UI never enters an inconsistent state

## Results Center

After the pipeline completes, browse all generated artifacts through the Results Center.

### Access

- From **Project Detail** → click "Results" button
- From **Pipeline Page** → click "View Results" after completion

### Tabs

| Tab | Content |
|-----|---------|
| **Requirements** | Functional, non-functional, business rules, constraints, actors. Searchable and filterable by type. |
| **Decisions** | Architecture decisions with reason, confidence, supporting requirements, conflict resolution. |
| **Architecture** | Model overview, elements by type, relationships. Shows validity status. |
| **Technology** | Recommended technologies with alternatives, trade-offs, scores, and explanations. |
| **Validation** | Compliance score, risk assessments, architecture smells, requirement coverage. |
| **Quality** | 14 quality dimensions, technical debt items, improvement recommendations. |

### API Endpoints Consumed (Read-Only)

| Endpoint | Tab |
|----------|-----|
| `GET /api/projects/{id}/requirements` | Requirements |
| `GET /api/projects/{id}/decisions` | Decisions |
| `GET /api/projects/{id}/architecture-model` | Architecture |
| `GET /api/projects/{id}/technology-recommendations` | Technology |
| `GET /api/projects/{id}/validation` | Validation |
| `GET /api/projects/{id}/quality` | Quality |

## Architecture Visualization Studio

Interactive graph visualization of the generated architecture model.

### Access

- From **Results Center → Architecture tab** → click "Open Visualization"
- From **Project Detail** → navigate to architecture studio

### Features

| Feature | Description |
|---------|-------------|
| **Graph Rendering** | React Flow-based node/edge visualization with smooth step edges |
| **View Modes** | Component, Layer, Relationship, Dependency views |
| **Search** | Search elements by name or type |
| **Filter** | Filter by element type (Service, Database, API, etc.) |
| **Selection** | Click a node to view details, connected elements highlighted |
| **Zoom/Pan** | Mouse wheel zoom, drag to pan, fit-to-screen control |
| **MiniMap** | Overview mini-map in bottom-right corner |
| **Details Panel** | Right sidebar showing element details, attributes, relationships |
| **Summary Panel** | Left sidebar with model stats, element/relationship type counts |

### Visualization Controls

| Control | Action |
|---------|--------|
| Mouse wheel | Zoom in/out |
| Click + drag | Pan the canvas |
| Click node | Select and show details |
| Click pane | Deselect |
| MiniMap | Navigate overview |
| Controls | Zoom in, zoom out, fit view |

### API Endpoints Consumed

| Endpoint | Purpose |
|----------|---------|
| `GET /api/projects/{id}/architecture-model` | Model metadata + elements/relationships |
| `GET /api/architecture/{modelId}/graph` | Graph data with pre-computed node degrees |

## Executive Dashboard

Professional single-page summary of the entire AI analysis. Understand your project in seconds.

### Access

- From **Project Detail** → click "Dashboard" button
- Direct URL: `/projects/:id/executive-dashboard`

### Dashboard Sections

| Section | Content |
|---------|---------|
| **Project Summary** | Name, status, documents, requirements, decisions, technologies |
| **Architecture Overview** | Elements, relationships, model validity, validation errors |
| **Quality Summary** | Overall score ring, maintainability/security/performance/scalability bars, technical debt |
| **Validation Summary** | Compliance ring, coverage, risk score, critical issues, warnings |
| **Technology Summary** | Technology chips, alternatives count, compatibility |
| **AI Executive Summary** | Strengths, weaknesses, risks, recommendations — derived from backend data |

### Reusable Dashboard Widgets

| Widget | Description |
|--------|-------------|
| `ProgressRing` | SVG circular progress with animated stroke |
| `MetricTile` | Icon + label + value metric card |
| `StatusChip` | Colored status pill |
| `SummarySection` | Titled card container |
| `ScoreBar` | Horizontal progress bar with label |

### Data Sources

All data is read from existing backend endpoints — no new API calls. The dashboard composes:

| Endpoint | Dashboard Section |
|----------|-------------------|
| `GET /api/projects/{id}` | Project metadata |
| `GET /api/projects/{id}/documents` | Document count |
| `GET /api/projects/{id}/requirements` | Requirements list |
| `GET /api/projects/{id}/decisions` | Decisions list |
| `GET /api/projects/{id}/architecture-model` | Architecture stats |
| `GET /api/projects/{id}/technology-recommendations` | Technology list |
| `GET /api/projects/{id}/validation` | Validation metrics |
| `GET /api/projects/{id}/quality` | Quality scores |

## Export & Report Center

Centralized location for downloading every analysis report in multiple formats.

### Access

- From **Project Detail** → click "Export" button
- From **Executive Dashboard** → click "Export" button
- From **Results Center** → click "Export" button
- Direct URL: `/projects/:id/export`

### Supported Reports

| Report | Formats | Backend Endpoint |
|--------|---------|-----------------|
| **Architecture Model** | JSON, YAML | `GET /api/architecture/{modelId}/export?format=` |
| **Validation Report** | JSON, YAML, Markdown, HTML | `GET /api/projects/{id}/validation/export?format=` |
| **Quality Report** | JSON, YAML, Markdown, HTML | `GET /api/projects/{id}/quality/report?format=` |
| **Technology Recommendations** | JSON, YAML, Markdown | `GET /api/projects/{id}/technology-recommendations/export?format=` |

### Export Flow

1. Click a format badge on any report card
2. Backend generates content in the selected format
3. File is downloaded to your browser's default download location
4. Export appears in the history table with status, size, and timestamp

### Features

| Feature | Description |
|---------|-------------|
| **One-click download** | Click format badge to instantly generate and download |
| **Export history** | Track all past exports with status, size, timestamp |
| **Re-download** | Click "Re-download" in history to save a previous export again |
| **Error handling** | Failed exports shown with error message, dismissible |
| **Loading state** | Spinner on active export, disabled buttons during generation |

### Reusable Components

| Component | Description |
|-----------|-------------|
| `ExportCard` | Report type card with format badges and download triggers |
| `FormatBadge` | Colored pill showing format (JSON, YAML, MD, HTML) |
| `DownloadButton` | Animated download button with loading state |
| `HistoryTable` | Sortable table of past exports with re-download links |
| `ReportPreview` | Modal overlay for previewing report content (HTML renders as DOM) |

## Product Polish (v10.8)

Professional-grade UX improvements across the entire Web Studio.

### Improvements

| Category | Changes |
|----------|---------|
| **Code Splitting** | All 18 pages lazy-loaded via `React.lazy()` + `<Suspense>`. Initial bundle reduced from 660KB to 607KB with 25+ async chunks. |
| **Accessibility** | ARIA tab roles on Results page, `aria-label` on all icon-only buttons, `aria-expanded`/`aria-haspopup` on user menu, `aria-pressed` on view mode toggles, `aria-describedby` on disabled tooltip, `role="alert"` on error banners. |
| **Focus Indicators** | Consistent `focus-visible:ring-2` across all interactive elements: Button, Sidebar NavLink, Header buttons, form inputs, tab buttons, raw buttons. |
| **Error States** | New `ErrorState` component replaces 6 bare inline error layouts across pages. |
| **Empty States** | PipelinePage and ExportCenterPage now use the shared `EmptyState` component. |
| **Typography** | Ultra-small `text-[10px]` labels upgraded to `text-xs` for readability. Architecture Studio heading increased to `text-base`. |
| **Responsive** | Project Detail page actions wrap on narrow screens. Architecture Studio view mode buttons use `text-xs`. |
| **Consistent Spacing** | Normalized to `mb-6` / `gap-6` baseline across all pages. |
| **Form Inputs** | Login/Register pages upgraded from `focus:ring-1` to `focus-visible:ring-2` for consistent focus behavior. |

### New Components

| Component | Description |
|-----------|-------------|
| `ErrorState` | Reusable error page with title, description, retry button. Replaces bare error layouts. |

## Screenshots

> Screenshots will be added in future releases.

## Roadmap

- **v10.1** - Authentication + Project Management
- **v10.2** - Document upload and management
- **v10.3** - AI Pipeline Runner (end-to-end execution)
- **v10.4** - Results Center (read-only browsing of all pipeline artifacts)
- **v10.5** - Architecture Visualization Studio (interactive graph rendering)
- **v10.6** - Executive Dashboard (project summary + AI insights)
- **v10.7** - Export & Report Center (multi-format download)
- **v10.8** - Product Polish (accessibility, code splitting, consistency)
- **v11.0** - Real-time collaboration features

## License

Private — AutoArchAI
