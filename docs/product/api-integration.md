# AutoArchAI API Integration

## 1. Request/response format

### Standard wrapper

All API responses follow this format:

```typescript
interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
  timestamp: string  // ISO 8601
}
```

### Request conventions

- All mutation (non-GET) requests send an object as the request body
- POST requests use JSON body for operations and FormData for file upload
- Authorization is handled via a Bearer JWT token in the Authorization header
- GET query parameters use standard URL query strings

### Response parsing

The axios response interceptor strips the ApiResponse wrapper automatically so the application code only works with the inner `data` field.

```typescript
// shared/lib/api-client.ts
apiClient.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && body.success !== undefined) {
      return { ...response, data: body.data }
    }
    return response
  },
  (error) => Promise.reject(error)
)
```

## 2. Error handling

### HTTP status mapping

| Status | Meaning | Frontend action |
|--------|---------|-----------------|
| 200 | OK | handle data normally |
| 400 | Bad request | show validation alert |
| 401 | Unauthorized | trigger token refresh flow |
| 403 | Forbidden | show permission alert |
| 404 | Not found | show not found message |
| 409 | Conflict | show conflict message |
| 422 | Validation | show field-level errors |
| 429 | Rate limit | show 'too many requests' with retry timer |
| 500 | Server error | show generic error toast |

### Error display pattern

```typescript
import { useToast } from '@/shared/components/ui/use-toast'
import { useMutation } from '@tanstack/react-query'

export function useCreateProject() {
  const { toast } = useToast()
  return useMutation({
    mutationFn: (payload) => apiClient.post('/projects', payload),
    onError: (error: any) => {
      const msg = getErrorMessage(error)
      toast({ variant: 'destructive', title: 'Error', description: msg })
    },
    onSuccess: () => {
      toast({ variant: 'success', title: 'Created', description: 'Project created.' })
    },
  })
}
```

## 3. Loading states

### Suspense pattern

Use Suspense with React Query to manage loading states at the page level:

```typescript
// app/projects/page.tsx
<Suspense fallback={<PageSkeleton />}>
  <ProjectList />
</Suspense>
```

### In-component loading

```typescript
function ProjectList() {
  const { data, isLoading, isError, error } = useProjects()

  if (isLoading) return <DataTableSkeleton rows={5} columns={3} />
  if (isError) return <ErrorState message={getErrorMessage(error)} onRetry={refetch} />
  if (!data || data.length === 0) return <EmptyState title="No projects yet" action={<Button>Create Project</Button>} />

  return <DataTable data={data} columns={columns} />
}
```

### Loading states summary

| State | Visual treatment |
|-------|------------------|
| loading | Skeleton placeholders |
| error | ErrorState component with retry |
| empty | EmptyState with action CTA |
| success | Normal data display |
| refetching | Subtle opacity overlay + spinner |
| mutation load | Button disabled + spinner |

## 4. Pagination

### Backend pagination

Pagination is URI-based using page and size query params. Currently there's no page/size in the API spec, but they may be added. Frontend should prepare:

```typescript
// shared/hooks/usePaginatedQuery.ts
export function usePaginatedQuery<T>(key: string, endpoint: string) {
  const [page, setPage] = useState(1)
  const [size] = useState(20)

  return {
    ...useQuery({
      queryKey: [key, { page, size }],
      queryFn: () => apiClient.get(endpoint, { params: { page, size } }),
      placeholderData: keepPreviousData,
    }),
    page,
    setPage,
    size,
  }
}
```

Client-side pagination should be used as a fallback:

```typescript
function DataTable({ data, pageSize = 20 }: { data: any[]; pageSize?: number }) {
  const [page, setPage] = useState(1)
  const totalPages = Math.ceil(data.length / pageSize)
  const currentData = data.slice((page - 1) * pageSize, page * pageSize)

  return (
    <>
      <Table data={currentData} />
      <Pagination page={page} totalPages={totalPages} onChange={setPage} />
    </>
  )
}
```

## 5. File upload pattern

### multipart file upload with progress

```typescript
export function useFileUpload(projectId: string) {
  const queryClient = useQueryClient()
  const { toast } = useToast()

  return useMutation({
    mutationFn: async ({ file }: { file: File }) => {
      const formData = new FormData()
      formData.append('file', file)
      return apiClient.post('/projects/${projectId}/documents', formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
        onUploadProgress: (progressEvent) => {
          const percent = Math.round((progressEvent.loaded * 100) / (progressEvent.total || file.size))
          // store progress in component state
          uploadProgressTracker = percent
        },
      })
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['documents', projectId] })
      toast({ variant: 'success', description: 'Document uploaded.' })
    },
    onError: (error: any) => {
      const msg = getErrorMessage(error)
      toast({ variant: 'error', description: 'Upload failed: ' + msg })
    },
  })
}
```

### Client-side validation

```typescript
const ACCEPTED_TYPES = ['application/pdf', 'application/msword',
  'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'text/plain']
const MAX_SIZE = 50 * 1024 * 1024 // 50 MB

function validateFile(file: File): string | null {
  if (!ACCEPTED_TYPES.includes(file.type)) return 'Invalid file type. Accepted: PDF, DOC, DOCX, TXT.'
  if (file.size > MAX_SIZE) return 'File is too large. Maximum size is 50 MB.'
  return null
}
```

## 6. Polling for long-running operations

### Parse status polling

```typescript
export function useDocumentParseStatus(documentId: string) {
  return useQuery({
    queryKey: ['documents', documentId, 'status'],
    queryFn: () => apiClient.get('/documents/${documentId}'),
    refetchInterval: (query) => {
      const data = query.state.data
      const status = data?.status
      if (status === 'processing' || status === 'uploaded') return 5000
      return false
    },
    enabled: !!documentId,
  })
}
```

The polling automatically stops when the status transitions to `parsed` or `failed`.

### Pattern for other long operations

Architecture generation and validation runs follow the same polling pattern:

```typescript
refetchInterval: (query) => {
  const status = query.state.data?.status
  return (status === 'processing') ? 3000 : false
}
```

## 7. WebSocket readiness

WebSockets are not used for v1. As a preparation, the API middleware is structured to allow easy addition of a WebSocket layer:

```typescript
// shared/middleware/websocket.ts (future)
class WebSocketManager {
  private ws: WebSocket | null = null
  private listeners: Map<string, Function[]> = new Map()

  connect(token: string) {
    this.ws = new WebSocket('wss://api.autoarchai.com/ws?token=' + token)
    this.ws.onmessage = (event) => {
      const msg = JSON.parse(event.data)
      const listeners = this.listeners.get(msg.type) || []
      listeners.forEach(fn => fn(msg.payload))
    }
  }

  on(event: string, callback: Function) {
    if (!this.listeners.has(event)) this.listeners.set(event, [])
    this.listeners.get(event)!.push(callback)
  }

  disconnect() { this.ws?.close() }
}
```

Potential websocket events for future:
- `parse.complete` - document parsing finished
- `reasoning.progress` - real-time reasoning updates
- `validation.complete` - validation run finished
- `quality.complete` - quality evaluation finished

## 8. API versioning

### URL path versioning

```
/api/v1/auth/login
/api/v1/projects
/api/v1/projects/{id}
```

v1 is the initial version. The base URL is configurable:

```typescript
const baseURL = process.env.NEXT_PUBLIC_API_URL + '/api/v1'
```

### Version handling

- breaking changes -> increment version in URL
- additive changes -> same version
- frontend pins to a specific version
- version negotiation using Accept header can be added later

## 9. Common API call patterns

### GET request with query parameters

```typescript
const { data } = await apiClient.get('/projects', {
  params: { sort: 'updatedAt', order: 'desc' }
})
```

### POST request with JSON body

```typescript
const { data } = await apiClient.post('/projects', {
  projectName: 'My Project',
  description: 'This is a description'
})
```

### GET request by path parameter

```typescript
const { data } = await apiClient.get('/projects/${id}')
```

### Trigger operation with no body

```typescript
const { data } = await apiClient.post('/projects/${id}/architecture-model')
```

### Export download

```typescript
const apiClient.get('/architecture/${modelId}/export', {
  params: { format: 'JSON' },
  responseType: 'blob',
}).then(response => {
  const url = window.URL.createObjectURL(response.data)
  const a = document.createElement('a')
  a.href = url
  a.download = 'architecture-model.json'
  a.click()
  window.URL.revokeObjectURL(url)
})
```

### Error retry with exponential backoff

React Query handles retry by default. The default configuration:

```typescript
const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: 3,
      retryDelay: (attempt) => Math.min(1000 * 2 ** attempt, 30000),
    },
  },
})
```

## 10. Optimistic updates

For quick-responding features like toggling project status:

```typescript
export function useToggleProjectStatus(id: string) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: { status: string }) =>
      apiClient.patch('/projects/${id}', payload),
    onMutate: async (payload) => {
      await queryClient.cancelQueries(['projects', 'list'])
      const previous = queryClient.getQueryData(['projects', 'list'])
      // optimistically update the cache
      return { previous }
    },
    onError: (error, _, context) => {
      queryClient.setQueryData(['projects', 'list'], context?.previous)
    },
  })
}
```
