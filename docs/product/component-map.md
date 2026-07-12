# AutoArchAI Component Map

## 1. Layout Components

### AppShell

The top-level wrapper for authenticated pages.

```
+-- <AppShell> -------------------------------+
|  +-- <Header />                             |
|  +-- <div class="flex">                    |
|  |   +-- <Sidebar />                      |
|  |   +-- <main> <Outlet /> </main>        |
|  +-- +-- </div>                           |
|  +-- <StatusBar /> (optional)              |
+--------------------------------------------+
```

Props: none (renders sidebar, header, outlet)

### Sidebar

Navigation panel on the left side.

```
+-- <Sidebar> ---------------------+
|  +-- Logo                        |
|  +-- NavGroup "Main"            |
|  |   +-- NavItem icon label      |
|  |   +-- NavItem icon label      |
|  |   +-- NavItem icon label      |
|  +-- NavGroup "Project"         |
|  |   +-- NavItem icon label      |
|  |   +-- NavItem icon label      |
|  |   +-- ...                     |
|  +-- Collapse button             |
+----------------------------------+
```

Props: collapsed: boolean, onToggle: () => void, items: NavItem[]

### Header

Top bar with title, breadcrumbs, and actions.

```
+-- <Header> ------------------------------------------+
|  +-- Breadcrumb: item > item > item                 |
|  +-- <span class="page-title">Title</span>          |
|  +-- <div class="actions">                          |
|  |   +-- <Button variant="primary" />               |
|  |   +-- <UserMenu />                               |
|  +-- </div>                                          |
+-------------------------------------------------------+
```

Props: title: string, breadcrumbs: BreadcrumbItem[], actions: ReactNode[]

### PageContainer

Consistent page wrapper for content.

```
+-- <PageContainer> ------------------+
|  +-- content                        |
+-- ---------------------------------+
```

Props: className?: string, children: ReactNode

### PipelineProgress

Horizontal progress bar showing the pipeline stages.

```
+-- <PipelineProgress> -------------------------------------------+
|  Step1_bullet ---> Step2_bullet (active) ---> Step3_bullet ...  |
|  (color-coded: green=done, blue=active, gray=pending, red=error)|
+-----------------------------------------------------------------+
```

Props: steps: PipelineStep[], currentStep: number, onStepClick?: (step: number) => void

## 2. Data display components

### DataTable

Tabular data display with sorting, pagination.

```
+-- <DataTable> --------------------------------+
|  +-- <thead>                                 |
|  |   +-- <Th sortable> Column A</Th>         |
|  |   +-- <Th sortable> Column B</Th>         |
|  |   +-- <Th> Actions</Th>                   |
|  +-- <tbody>                                 |
|  |   +-- <Tr> <Td>...</Td> <Td>...</Td> </Tr>|
|  |   +-- <Tr> <Td>...</Td> <Td>...</Td> </Tr>|
|  +-- </tbody>                                 |
|  +-- <Pagination />                           |
+------------------------------------------------+
```

Props: columns: Column[], data: any[], onSort?: (key: string) => void, sortKey?: string, sortDir?: 'asc'|'desc', loading?: boolean

### Card

Content container with optional header.

```
+-- <Card> ------------------------------+
|  +-- <CardHeader>                     |
|  |   +-- <CardTitle> Title </CardTitle>|
|  |   +-- <CardDescription> desc </CardDescription>|
|  +-- <CardContent>                    |
|  |   +-- content                      |
|  +-- <CardFooter>                     |
|  |   +-- actions                      |
+--------------------------------------+
```

Props: title?: string, description?: string, children: ReactNode, actions?: ReactNode, className?: string

### Stat

Single metric display with label.

```
+-- <Stat> ------+
|  +-- value     |
|  +-- label     |
+-- ------------+
```

Props: value: string | number, label: string, trend?: 'up' | 'down' | 'neutral', color?: string

### Badge

Small label for status display.

```
+-- <Badge variant="success"> Completed </Badge>
+-- <Badge variant="warning"> Pending </Badge>
+-- <Badge variant="danger"> Failed </Badge>
+-- <Badge variant="info"> Processing </Badge>
```

Props: variant: 'success' | 'warning' | 'danger' | 'info' | 'neutral', children: ReactNode

### Tag

Keyword/classification label.

```
+-- <Tag> requirement </Tag>
+-- <Tag> performance </Tag>
```

Props: children: ReactNode, removable?: boolean, onClick?: () => void

## 3. Form components

### Input

Text input with label and error state.

```
+-- <Input> ------+
|  +-- label      |
|  +-- [_________]|
|  +-- error msg  |
+-- -------------+
```

Props: label: string, name: string, error?: string, type?: string, placeholder?: string

### Select

Dropdown select with options.

```
+-- <Select> ----+
|  +-- label      |
|  +-- [v opt1]  |
|  |   | opt1    |
|  |   | opt2    |
|  +-- error msg  |
+-- -------------+
```

Props: label: string, name: string, options: { value: string; label: string }[], error?: string

### FileUpload

Drag-and-drop file upload component.

```
+-- <FileUpload> ------------------------------+
|  +-- dashed border area                      |
|  |   +-- file icon                           |
|  |   +-- "Drag & drop or click to upload"    |
|  |   +-- "Accepted: PDF, DOC, DOCX, TXT"    |
|  |   +-- "Max: 50 MB"                      |
|  +-- uploaded file list                      |
|  |   +-- filename + size + remove button     |
|  +-- <ProgressBar /> (during upload)         |
+-----------------------------------------------+
```

Props: onUpload: (file: File) => void, accept: string[], maxSize: number, multiple?: boolean

### Button

Action button with variants.

```
+-- <Button variant="primary" /> Primary
+-- <Button variant="secondary" /> Secondary
+-- <Button variant="danger" /> Danger
+-- <Button variant="ghost" /> Ghost
+-- <Button variant="outline" /> Outline
+-- <Button variant="link" /> Link
+-- <Button loading /> Loading (spinner state)
```

Props: variant: string, loading?: boolean, disabled?: boolean, children: ReactNode, onClick?: () => void, size?: 'sm' | 'default' | 'lg'

## 4. Feedback components

### Toast

Temporary notification.

```
+-- <Toast> ----+
|  +-- type icon|
|  +-- title    |
|  +-- message  |
|  +-- close btn|
+-- -----------+
```

Props: title: string, description?: string, variant: 'success' | 'error' | 'warning' | 'info', duration?: number

### Alert

Inline notification within page content.

```
+-- <Alert variant="error"> ----+
|  +-- AlertTriangle icon       |
|  +-- "Error description"      |
+-- --------------------------+
```

Props: variant: 'info' | 'success' | 'warning' | 'error', children: ReactNode

### Modal

Dialog overlay.

```
+-- <Modal> -------------------------+
|  +-- backdrop (click to close)    |
|  +-- <ModalContent>               |
|  |   +-- <ModalHeader> title     |
|  |   +-- <ModalBody> content     |
|  |   +-- <ModalFooter> actions   |
|  +-- </ModalContent>              |
+----------------------------------+
```

Props: open: boolean, onClose: () => void, title: string, children: ReactNode

### Skeleton

Loading placeholder.

```
+-- <Skeleton variant="text" width="200px" />
+-- <Skeleton variant="circle" size="40px" />
+-- <Skeleton variant="rect" width="300px" height="200px" />
```

Props: variant: 'text' | 'circle' | 'rect', width?: string, height?: string

### Spinner

Loading indicator.

```
+-- <Spinner size="sm" /> small
+-- <Spinner size="default" /> medium
+-- <Spinner size="lg" /> large
```

Props: size: 'sm' | 'default' | 'lg', className?: string

## 5. Chart and visualization components

### ScoreGauge

Circular gauge showing a score 0-100.

```
    87
    .  .
  .      .
 .   []   .
  .      .
    .  .
```

Props: score: number (0-100), size?: number, label?: string, thresholds?: { warning: number; danger: number }

### TrendLine

Line chart for time-series data.

```
+------------------+
|  /\    /\/\    /\
| /  \  /    \  /  \
|/    \/      \/
+------------------+
```

Props: data: { date: string; value: number }[], lines: { key: string; color: string; name: string }[]
width: number, height: number

### BarChart

Bar chart for categorical data.

Props: data: { category: string; value: number }[], horizontal?: boolean

### PieChart

Pie or donut chart for proportions.

Props: data: { label: string; value: number; color: string }[], donut?: boolean

### GraphVisualization

Interactive node-edge graph. Wraps react-flow.

```
+-- <GraphVisualization> ----------------+
|  +-- Toolbar: select, pan, zoom, fit  |
|  +-- ReactFlow canvas                 |
|  |   +-- Node components               |
|  |   +-- Edge components               |
|  +-- Info panel (right sidebar)       |
+----------------------------------------+
```

Props: nodes: GraphNode[], edges: GraphEdge[], onNodeClick: (id: string) => void, onEdgeClick: (id: string) => void

## 6. Navigation components

### Tabs

Horizontal tab navigation.

```
+-- <Tabs> ---------------+
|  Tab1 | Tab2 | Tab3     |
+-- ---------------------+
```

Props: tabs: { id: string; label: string }[], activeTab: string, onChange: (id: string) => void

### Breadcrumb

Hierarchical navigation path.

```
+-- <Breadcrumb> ----+
|  Home > Projects >|
|  Project Alpha >  |
|  Documents        |
+------------------+
```

Props: items: { label: string; href?: string }[]

## 7. Shared utility components

### EmptyState

Displayed when there is no data.

```
+-- <EmptyState> ---------------+
|  +-- icon (large)             |
|  +-- title                    |
|  +-- description              |
|  +-- action button            |
+-- --------------------------+
```

Props: icon?: ReactNode, title: string, description?: string, action?: ReactNode

### ErrorState

Displayed on fetch error.

```
+-- <ErrorState> ---------------+
|  +-- AlertTriangle icon       |
|  +-- error message            |
|  +-- [Retry button]           |
+-- --------------------------+
```

Props: message: string, onRetry?: () => void

### PageSkeleton

Full-page loading placeholder.

```
+-- <PageSkeleton> ----------------+
|  +-- Header skeleton (200x20)   |
|  +-- Content skeleton blocks    |
|  |   +-- block 1                |
|  |   +-- block 2                |
|  |   +-- block 3                |
+-- ----------------------------+
```

Props: rows?: number

## 8. Component state matrix

| Component | Loading | Empty | Error | Success | Edge case |
|-----------|---------|-------|-------|---------|-----------|
| DataTable | Skeleton rows | EmptyState | ErrorState | Table + pagination | Single row, many rows |
| Card | N/A | N/A | N/A | Card content | Overflow content |
| Form | disabled submit | N/A | inline errors | success toast | Validation errors |
| FileUpload | Progress bar | upload prompt | error toast | file list | Re-upload, large file |
| Graph | Spinner overlay | No model prompt | error toast | Interactive graph | Many nodes, zoom level |
| Stats | Skeleton stat | 0 value | N/A | stat display | Large numbers, decimals |
| Tabs | N/A | N/A | N/A | Tab content | Many tabs, active tab |
| Pipeline | Spinner | All gray | Red badges | Color-coded steps | All completed |
