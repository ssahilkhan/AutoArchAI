# AutoArchAI Web Studio - Product & Design

## Product Vision

AutoArchAI Web Studio is a cloud-based frontend that provides an intuitive interface for users to generate, reason about, and validate software architecture designs using AI. It bridges the gap between unstructured SRS documents and validated architecture models, accelerating early-stage architecture design for architects, tech leads, and developers.

The product enables a seamless pipeline: upload SRS documents, let AI extract and reason about requirements, decide on trade-offs, generate architecture models, recommend technologies, validate designs, and assess quality. All of this is delivered through a single-page application backed by microservices.

## Design Principles

### 1. Backend-as-truth
Frontend never stores mutable state that diverges from the backend. UI is a reflection of server data, managed by React Query. Offline/show-stale indicators notify the user when data cannot be refreshed.

### 2. Progressive disclosure
Show information incrementally at each step. Start with upload, then show results one at a time: requirements, conflicts, decisions, architecture, etc. Each step builds upon the previous.

### 3. Consistency and predictability
All views share the same structural layout. Data tables have uniform interaction patterns. Buttons live where users expect them.

### 4. Accessibility and responsiveness
Works on desktop and tablet. WCAG 2.1 AA minimum. Full keyboard and screen-reader support.

### 5. Decluttered defaults
Show essential content only. Extra information panels are contextually revealed via tabs and expandable sections.

## Tech Stack

| Category | Technology | Rationale |
|---|---|---|
| Framework | React 18 with Next.js | SPA+SSR hybrid, TypeScript native |
| Language | TypeScript 5.x | Type safety across entire codebase |
| Styling | Tailwind CSS 3.x | Utility-first, consistent spacing |
| Component Library | shadcn/ui | Customizable, Radix-based, accessible |
| Server State | TanStack Query v5 | Caching, refetch, pagination |
| Client State | Zustand | Lightweight global store |
| Routing | React Router v6 | Nested layouts, declarative |
| Charts / visualization | Recharts, react-flow | Charting and graph rendering |
| Forms | React Hook Form + Zod | Runtime validation |
| HTTP client | Axios | Interceptors, cancellation |
| Icons | Lucide | Consistent, tree-shakeable |

## Application Shell

The application uses a persistent layout with three areas:

```
+------------------------------------------------------------------------+
| Header                                    [User icon] [Logout]         |
+--------+---------------------------------------------------------------+
|        |                                                               |
| Sidebar|  Content Area                                                 |
| Icon + |  <Outlet />                                                   |
| Label  |                                                               |
|        |                                                               |
|        |                                                               |
| Collapse|                                                               |
+--------+---------------------------------------------------------------+
```

- Sidebar: Fixed-width, collapsible menu. When collapsed, icons with tooltips.
- Header: Page title, breadcrumb, global actions, user menu.
- Content Area: Main route outlet. Spans the rest of the viewport.
- Status bar (optional): Bottom bar with connection state and last sync.

## Page layout

Every page follows this structure:

```
+--------------------------------------------------+
| Page Header                                       |
| [Back]  Title                              [Actions] |
| Breadcrumb > sub > item                          |
|--------------------------------------------------|
| Tabs: item 1 | item 2 | item 3                   |
|--------------------------------------------------|
| Content                                           |
| Uses a 12-column grid, dividable into:            |
| halves (6+6), thirds (4+4+4), quarters (3+3+3+3) |
+--------------------------------------------------+

## Color Palette

| Token | Value | Usage |
|---|---|---|
| primary-50 | #e0e7ff | light backgrounds |
| primary-500 | #6366f1 | buttons, active states |
| primary-600 | #4f46e5 | hover, pressed |
| neutral-50 | #f8fafc | page background |
| neutral-100 | #f1f5f9 | card / input background |
| neutral-200 | #e2e8f0 | borders |
| neutral-500 | #64748b | secondary text |
| neutral-700 | #334155 | body text |
| neutral-900 | #0f172a | headings |
| success-500 | #22c55e | approved actions |
| warning-500 | #eab308 | alerts |
| danger-500 | #ef4444 | errors |
| info-500 | #3b82f6 | info banners |
| status-pending | #94a3a8 | pending pipeline step |
| status-active | #3b82f6 | active step |
| status-success | #22c55e | completed step |
| status-failure | #ef4444 | failed step |

## Typography

Font: Inter, system-ui, -apple-system, sans-serif

| Token | Value | Used for |
|---|---|---|
| --font-xs | 0.75rem (12px) | footnotes |
| --font-sm | 0.875rem (14px) | body text |
| --font-base | 1rem (16px) | main body |
| --font-lg | 1.125rem (16px) | lead text |
| --font-xl | 1.25rem (20px) | sub-headings |
| --font-2xl | 1.5rem (24px) | page titles |
| --font-3xl | 1.875rem (30px) | h2 |
| --font-4xl | 2.25rem (36px) | h1 |

Weights: normal (400), medium (500), semibold (600), bold (700)

Spacing: Tailwind standard 4-step base (0.25rem increments).

Shadows: card 0-1-1-2 for subtle depth, modal 0-10-25-15 for dialogs.

## Navigation design

- sidebar: first-level navigation, shows main app sections
- horizontal tab: second-level navigation within a section
- breadcrumb: third-level, within a page hierarchy

The sidebar groups items into logical sections:
- Home (Dashboard)
- Projects
- Settings

Each project gets its own local context sidebar with items:

- Overview
- Documents
- Requirements
- Decisions
- Architecture
- Technology
- Validation
- Quality
- Export

## Visual identity

- Clean, white, airy
- blue primary for interactive elements
- Sans-serif typography
- Color used semantically: green for success, red for errors, amber for warnings
- subtle shadows for depth on cards and modals

## Design tokens reference

### CSS custom properties

```css
/* Colors */
--color-primary-50: #eef2ff;
--color-primary-100: #e0e7ff;
--color-primary-200: #c7d2fe;
--color-primary-300: #a5b4fc;
--color-primary-400: #818cf8;
--color-primary-500: #6366f1;
--color-primary-600: #4f46e5;
--color-primary-700: #4338ca;
--color-primary-800: #3730a3;
--color-primary-900: #312e81;

--color-neutral-50: #f8fafc;
--color-neutral-100: #f1f5f9;
--color-neutral-200: #e2e8f0;
--color-neutral-300: #cbd5e1;
--color-neutral-400: #94a3b8;
--color-neutral-500: #64748b;
--color-neutral-600: #475569;
--color-neutral-700: #334155;
--color-neutral-800: #1e293b;
--color-neutral-900: #0f172a;

--color-success-500: #22c55e;
--color-warning-500: #eab308;
--color-danger-500: #ef4444;
--color-info-500: #3b82f6;

/* status colors for pipeline */
--status-pending: #94a3b8;
--status-in-progress: #3b82f6;
--status-success: #22c55e;
--status-failure: #ef4444;
--status-warning: #f59e0b;

/* Typography */
--font-family-inter: Inter, system-ui, -apple-system, sans-serif;
--font-size-xs: 0.75rem;
--font-size-sm: 0.875rem;
--font-size-base: 1rem;
--font-size-lg: 1.125rem;
--font-size-xl: 1.25rem;
--font-size-2xl: 1.5rem;
--font-size-3xl: 1.875rem;
--font-size-4xl: 2.25rem;

/* Font weights */
--fw-normal: 400;
--fw-medium: 500;
--fw-semibold: 600;
--fw-bold: 700;

/* Line heights */
--lh-tight: 1.2;
--lh-normal: 1.5;
--lh-relaxed: 1.8;

/* Spacing */
--space-1: 0.25rem;
--space-2: 0.5rem;
--space-3: 0.75rem;
--space-4: 1rem;
--space-5: 1.25rem;
--space-6: 1.5rem;
--space-8: 2rem;
--space-10: 2.5rem;
--space-12: 3rem;
--space-16: 4rem;

/* Radius */
--radius-sm: 4px;
--radius-md: 8px;
--radius-lg: 12px;
--radius-full: 9999px;

/* Shadows */
--shadow-card: 0 1px 3px rgba(0,0,0,0.12), 0 1px 2px rgba(0,0,0,0.08);
--shadow-dropdown: 0 4px 6px rgba(0,0,0,0.12);
--shadow-modal: 0 10px 25px rgba(0,0,0,0.15), 0 6px 10px rgba(0,0,0,0.12);
--shadow-button: 0 1px 2px rgba(0,0,0,0.08);

/* Z-index scale */
--z-dropdown: 100;
--z-sticky: 200;
--z-fixed-header: 300;
--z-modal-backdrop: 400;
--z-modal: 500;
--z-toast: 600;
--z-tooltip: 700;

/* Breakpoints */
--bp-mobile: 375px;
--bp-tablet: 768px;
--bp-laptop: 1024px;
--bp-desktop: 1280px;
--bp-ultrawide: 1536px;
```

### Component color mapping

| Component | Background | Text | Border | hover |
|-----------|------------|------|--------|-------|
| Button primary | primary-500 | white | primary-500 | primary-600 |
| Button secondary | white | neutral-700 | neutral-300 | neutral-50 |
| Button danger | danger-500 | white | danger-500 | danger-600 |
| Input | neutral-50 | neutral-700 | neutral-200 | focus: primary-500 |
| Card | white | neutral-700 | neutral-200 | neutral-50 |
| Table header | neutral-100 | neutral-700 | neutral-200 | - |
| Table row | white | neutral-700 | neutral-200 | neutral-50 |
| Link | transparent | primary-500 | - | primary-600 |
| Alert-success | green-50 | success-500 | success-300 | - |
| Alert-warning | amber-50 | warning-500 | warning-300 | - |
| Alert-error | red-50 | danger-500 | danger-300 | - |
| Alert-info | blue-50 | info-500 | info-200 | - |

### Iconography

Icons are Line-only with 1.5px stroke weight. Use Lucide icon set. common sizes:

- 16x16: inline, tag actions
- 18x18: button icons
- 20x20: navigation items
- 24x24: feature/page icons
- 32x32: large indicators

### Animation

```css
--duration-fast: 150ms;
--duration-normal: 300ms;
--duration-slow: 500ms;
--ease-standard: cubic-bezier(0.4, 0, 0.2, 1);
```

- hover/active: fast duration
- toggle/expand: normal duration
- modal/page transitions: slow duration
- easing: standard for all transitions
