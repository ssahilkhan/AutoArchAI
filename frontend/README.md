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

## Screenshots

> Screenshots will be added in future releases.

## Roadmap

- **v10.1** - Authentication + Project Management
- **v10.2** - Document upload and management
- **v10.3** - Architecture model visualization
- **v10.4** - Validation results dashboard
- **v11.0** - Full AI pipeline integration with real-time progress

## License

Private — AutoArchAI
