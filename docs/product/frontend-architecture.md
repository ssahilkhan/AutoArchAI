# AutoArchAI Frontend Architecture

## 1. Project Structure

```
frontend/
├── public/
│   └── favicon.ico
├── src/
│   ├── app/                    # Next.js app directory
│   │   ├── layout.tsx
│   │   ├── page.tsx            # Dashboard
│   │   ├── login/              # Auth pages
│   │   │   └── page.tsx
│   │   ├── register/
│   │   │   └── page.tsx
│   │   ├── projects/           # Project group
│   │   │   ├── page.tsx        # Project list
│   │   │   └── [id]/           # Single project
│   │   │       ├── page.tsx    # Overview
│   │   │       ├── documents/
│   │   │       ├── requirements/
│   │   │       ├── decisions/
│   │   │       ├── architecture/
│   │   │       ├── technology/
│   │   │       ├── validation/
│   │   │       ├── quality/
│   │   │       └── export/
│   │   └── admin/              # Admin panel
│   ├── features/               # Feature modules
│   │   ├── auth/
│   │   │   ├── components/     # LoginForm, RegisterForm
│   │   │   ├── hooks/          # useLogin, useRegister, useAuth
│   │   │   ├── types/          # User, AuthResponse
│   │   │   ├── api/            # auth.api.ts
│   │   │   └── store/          # auth.store.ts
│   │   ├── projects/
│   │   │   ├── components/     # ProjectCard, ProjectTable
│   │   │   ├── hooks/          # useProjects, useProject
│   │   │   ├── types/          # Project
│   │   │   └── api/            # projects.api.ts
│   │   ├── documents/
│   │   │   ├── components/     # FileUploader, DocumentList
│   │   │   ├── hooks/          # useDocuments, useParse
│   │   │   ├── types/          # Document, ParseProgress
│   │   │   └── api/            # documents.api.ts
│   │   ├── requirements/
│   │   │   ├── components/     # ReqList, ReqCard
│   │   │   ├── hooks/          # useRequirements, useKeywords
│   │   │   └── types/          # Requirement, Section
│   │   │   └── api/            # requirements.api.ts
│   │   ├── reasoning/
│   │   │   ├── components/     # ObservationList, ConflictList
│   │   │   ├── hooks/          # useReasoning, useConflicts
│   │   │   ├── types/          # Session, Conflict
│   │   │   └── api/            # reasoning.api.ts
│   │   ├── decisions/
│   │   │   ├── components/     # DecisionCard, CompareView
│   │   │   ├── hooks/          # useDecisions, useDecision
│   │   │   ├── types/          # Decision
│   │   │   └── api/            # decisions.api.ts
│   │   ├── architecture/
│   │   │   ├── components/     # GraphCanvas, NodePanel
│   │   │   ├── hooks/          # useArchitecture, useGraph
│   │   │   ├── types/          # ModelNode, ModelEdge
│   │   │   └── api/            # architecture.api.ts
│   │   ├── technology/
│   │   │   ├── components/     # TechCard, CompMatrix
│   │   │   ├── hooks/          # useTech, useAlternatives
│   │   │   ├── types/          # Technology
│   │   │   └── api/            # tech.api.ts
│   │   ├── validation/
│   │   │   ├── components/     # ValDashboard, SmellList
│   │   │   ├── hooks/          # useValidation, useRisks
│   │   │   ├── types/          # Report, Smell, Risk
│   │   │   └── api/            # validation.api.ts
│   │   ├── quality/
│   │   │   ├── components/     # ScoreGauge, TrendChart
│   │   │   ├── hooks/          # useQuality, useQRecs
│   │   │   ├── types/          # QualityMetrics
│   │   │   └── api/            # quality.api.ts
│   │   ├── export/
│   │   │   ├── components/     # ExportModal, FormatSelector
│   │   │   ├── hooks/          # useExport
│   │   │   └── api/            # export.api.ts
│   │   └── user/
│   │       ├── components/     # ProfileForm, PasswordChange
│   │       ├── hooks/          # useProfile
│   │       ├── types/          # User
│   │       └── api/            # user.api.ts
│   ├── shared/                 # Cross-feature functionality
│   │   ├── components/
│   │   │   ├── ui/             # Button, Input, Modal, Card
│   │   │   ├── layout/         # AppShell, Sidebar, Header
│   │   │   ├── data/           # DataTable, Pagination, Skeleton
│   │   │   └── feedback/       # Toast, Alert, Spinner
│   │   ├── hooks/              # useDebounce, useClipboard
│   │   ├── lib/                # constants, formatters
│   │   ├── middleware/          # API middleware chain
│   │   └── types/              # Shared type definitions
│   ├── config/                 # App config
│   ├── styles/                 # Globals, tokens
│   └── assets/                 # Images, fonts, icons
├── .env
├── tsconfig.json
└── package.json
```

### Directory conventions

- Each feature module is self-contained: components, hooks, types, api functions, and stores.
- Shared code lives outside features and must not import from feature modules.
- Every file has a single responsibility. No barrel (index.ts) re-exports.

## 2. State Management

Dual-state approach: server state and client state.

### Server State (React Query)

All data from the backend is managed by React Query. Each query set is co-located in its feature module's api/ folder.

Example:
```typescript
// features/projects/api/projects.api.ts
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { apiClient } from '@/shared/lib/api-client'
import { Project } from '../types/project'

export const projectKeys = {
  all: ['projects'] as const,
  lists: () => [...projectKeys.all, 'list'] as const,
  detail: (id: string) => [...projectKeys.lists(), id] as const,
}

export function useProjects() {
  return useQuery({
    queryKey: projectKeys.lists(),
    queryFn: () => apiClient.get('/projects').then(res => res.data),
    staleTime: 2 * 60 * 1000,
  })
}

export function useProject(id: string) {
  return useQuery({
    queryKey: projectKeys.detail(id),
    queryFn: () => apiClient.get('/projects/${id}').then(res => res.data),
    enabled: !!id,
    staleTime: 60 * 1000,
  })
}

export function useCreateProject() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: { projectName: string; description: string }) =>
      apiClient.post('/projects', payload).then(res => res.data),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: projectKeys.all }),
  })
}
```

Data caching guarantees:
- Automatically cached and deduplicated
- Refetchable on mount and window focus
- Failed requests retry 3x with exponential backoff

### Client State (Zustand)

UI-only ephemeral data:
- Sidebar open/closed state
- Active tab within a page
- Temporary form values
- Notification queue

```typescript
// shared/stores/ui-store.ts
import { create } from 'zustand'

interface UIStore {
  sidebarOpen: boolean
  setSidebarOpen: (open: boolean) => void
  activeTab: string
  setActiveTab: (tab: string) => void
  notifications: Notification[]
  addNotification: (n: Notification) => void
  dismissNotification: (id: string) => void
}

export const useUIStore = create<UIStore>((set) => ({
  sidebarOpen: true,
  setSidebarOpen: (open) => set({ sidebarOpen: open }),
  activeTab: '',
  setActiveTab: (tab) => set({ activeTab: tab }),
  notifications: [],
  addNotification: (n) =>
    set((state) => ({ notifications: [...state.notifications, n] })),
  dismissNotification: (id) =>
    set((state) => ({
      notifications: state.notifications.filter((n) => n.id !== id),
    })),
}))
```

### Authentication State

Zustand + persist middleware:

```typescript
// features/auth/store/auth.store.ts
import { create } from 'zustand'
import { persist } from 'zustand/middleware'

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      user: null,
      token: null,
      refreshToken: null,
      setLogin: (user, token, refreshToken) => set({ user, token, refreshToken }),
      setTokens: (token, refreshToken) => set({ token, refreshToken }),
      logout: () => set({ user: null, token: null, refreshToken: null }),
    }),
    {
      name: 'auth-storage',
      partialize: (state) => ({ token: state.token, refreshToken: state.refreshToken }),
    }
  )
)
```

## 3. Authentication Flow

### Token storage
- Zustand persisted to localStorage (access token, refresh token)
- In-memory for the axios interceptor
- NOT in cookies (avoids CSRF)

### Token refresh flow
1. Every API call includes bearer token via request interceptor
2. On 401 response, the interceptor:
   - Checks if a refresh is in progress (semaphore lock)
   - POSTs to /auth/refresh with the refresh token
   - On success: updates tokens in Zustand, retries all waiting requests
   - On failure: logs out, redirects to login

```typescript
// shared/lib/api-client.ts
import axios from 'axios'
import { useAuthStore } from '@/features/auth/store/auth.store'

const apiClient = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL,
  timeout: 30000,
})

apiClient.interceptors.request.use((config) => {
  const token = useAuthStore.getState().token
  if (token) config.headers.Authorization = 'Bearer ${token}'
  return config
})

let isRefreshing = false
let failedQueue: Array<{ resolve: Function; reject: Function }> = []

apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config
    if (error.response?.status === 401 && !originalRequest._retry) {
      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          failedQueue.push({ resolve, reject })
        }).then((token) => {
          originalRequest.headers.Authorization = 'Bearer ${token}'
          return axios(originalRequest)
        })
      }
      originalRequest._retry = true
      isRefreshing = true
      try {
        const refreshToken = useAuthStore.getState().refreshToken
        const { data } = await axios.post(
          '${process.env.NEXT_PUBLIC_API_URL}/auth/refresh',
          { refreshToken }
        )
        const { accessToken, refreshToken: newRT } = data.data
        useAuthStore.getState().setTokens(accessToken, newRT)
        failedQueue.forEach(p => p.resolve(accessToken))
        failedQueue = []
        originalRequest.headers.Authorization = 'Bearer ${accessToken}'
        return axios(originalRequest)
      } catch (err) {
        failedQueue.forEach(p => p.reject(err))
        failedQueue = []
        useAuthStore.getState().logout()
        window.location.href = '/login'
        return Promise.reject(err)
      } finally {
        isRefreshing = false
      }
    }
    return Promise.reject(error)
  }
)

export { apiClient }
```

### Auto-logout triggers
- Refresh token expired
- User idle for configured time (default 30 min)
- Manual logout
- On logout: clear Zustand, clear React Query cache, redirect to login

## 4. API Client Layer

### Response envelope

```typescript
interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
  timestamp: string  // ISO 8601
}
```

### Error handling

```typescript
export function getErrorMessage(error: any): string {
  if (error.response) {
    const { status, data } = error.response
    switch (status) {
      case 400: return 'Bad request: ' + (data?.message || 'Check your input.')
      case 404: return 'Resource not found.'
      case 409: return 'Conflict: resource already exists.'
      case 422: return 'Validation error: ' + (data?.details?.join('; ') || 'Check inputs.')
      case 429: return 'Too many requests. Wait and try again.'
      case 500: return 'Server error. Try again later.'
      default: return 'Unexpected error: ' + error.message
    }
  } else if (error.request) {
    return 'Network error: Could not reach the server.'
  }
  return error.message
}
```

## 5. Routing Strategy

```
/ (dashboard)
/login (public)
/register (public)
/projects (protected)
  /projects/:id (protected, project-level)
    /projects/:id/overview (default)
    /projects/:id/documents
    /projects/:id/requirements
    /projects/:id/decisions
    /projects/:id/architecture
    /projects/:id/technology
    /projects/:id/validation
    /projects/:id/quality
    /projects/:id/export
    /projects/:id/settings
/settings (protected)
/admin (protected, admin role)
```

Protected route pattern:

```typescript
function AuthGuard({ children }: { children: React.ReactNode }) {
  const token = useAuthStore(s => s.token)
  const location = useLocation()
  if (!token) return <Navigate to="/login" state={{ from: location }} replace />
  return <>{children}</>
}
```

Nested project layout wraps all project sub-routes, providing project-specific sidebar and header.

## 6. Caching Strategy

| Data Type | staleTime | cacheTime | refetchOnMount | refetchInterval |
|---|---|---|---|---|
| User profile | Infinity | 30 min | false | null |
| Project list | 2 min | 30 min | true | null |
| Single project | 1 min | 30 min | true | null |
| Documents list | 30 s | 30 min | true | null |
| Doc parse status | 5 s | 2 min | true | 5 s (while parsing) |
| Requirements | Infinity | Infinity | false | null |
| Reasoning sessions | Infinity | Infinity | false | null |
| Decisions list | 1 min | Infinity | true | null |
| Architecture model | Infinity | Infinity | false | null |
| Graph nodes/edges | Infinity | Infinity | false | null |
| Validation reports | 2 min | 5 min | true | null |
| Quality data | 2 min | 5 min | true | null |
| Technology recs | 5 min | 10 min | true | null |
| Export results | 10 min | 10 min | false | null |

### Cache invalidation

- Create/update/delete project -> invalidate project list and detail
- Upload/delete document -> invalidate documents list
- Parse document -> invalidate document status + requirements
- Create decision -> invalidate decisions list
- Generate architecture -> invalidate model and history
- Run validation -> invalidate validation report and runs
- Evaluate quality -> invalidate quality data and history
- Run tech recommendations -> invalidate tech list and summary

## 7. Performance

- Lazy-load feature modules with React.lazy()
- useMemo and useCallback for referential stability
- Key list items with stable IDs
- React Query select for client-side filtering
- React.memo on pure presentational components
- Suspense boundaries around feature modules

## 8. Testing

- Unit tests: Jest + Testing Library for components
- Integration: multi-component interaction tests
- E2E: Playwright for core journeys
- Priority: auth, file upload, requirements view, pipeline progress
