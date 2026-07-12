# AutoArchAI Dashboard Wireframes

## 1. Main Dashboard

```
+---------------------------------------------------------------------------+
| Header                                        [User Menu] [Help] [Logout] |
+----------+----------------------------------------------------------------+
| Sidebar  | Dashboard                                                      |
|          |                                                                 |
| Home     | Quick search: [________________________]                       |
| Projects |                                                                 |
| Settings | +-------------------+ +---------------+ +--------------------+  |
|          | | Projects Overview | | Pipeline      | | Recent Activity   |  |
|          | |                   | | Status        | |                   |  |
|          | | Total: 12         | |               | | Alex parsed doc   |  |
|          | | Active: 8         | | 5 In progress | | in Payment Proj   |  |
|          | | Completed: 3      | | 3 Completed   | |                   |  |
|          | | Archived: 1       | | 2 New         | | Priya decided     |  |
|          | +-------------------+ +---------------+ | Auth Gateway      |  |
|          |                                          | in Identity Proj  |  |
|          | +--------------------------------------+ |                   |  |
|          | | Recent Projects                      | | Morgan generated  |  |
|          | |                                       | | arch model       |  |
|          | | Project Name   | Status    | Updated | | in Core API Proj  |  |
|          | | --------------------------------------| +-------------------+  |
|          | | Payment Sys v2 | 85% done  | now     |                       |
|          | | Identity Proj  | 62% done  | 2h ago  |                       |
|          | | Core API       | 22% done  | 1d ago  | +--------------------+|
|          | | Data Lake      | 25% done  | 3d ago  | | Insights          ||
|          | | Audit Service  | 10% done  | 1w ago  | | Most active       ||
|          | +--------------------------------------+ | area: Decisions    ||
|          |                                          | Avg pipeline       ||
|          | +-----------+ +----------+ +----------+  | completeness: 42% ||
|          | | Create    | | View All | | Export   |  |                   ||
|          | +-----------+ +----------+ +----------+  +--------------------+||
+----------+----------------------------------------------------------------+
```

### Layout dimensions

- Sidebar: 240px width (collapsed: 64px)
- Dashboard content area: fills remaining width
- Project cards (upper row): 3 cards, each 1/3 width
- Recent projects table: full width
- Activity and insights side-by-side: 50% each

### Content hierarchy

1. Top: search bar + key actions (Create new project)
2. Upper row: quick stat cards (Projects, Pipeline, Activity)
3. Middle: Recent projects table (most important content)
4. Bottom: Activity feed + insights (secondary)

## 2. Project detail dashboard

```
+---------------------------------------------------------------------------+
| <- Back to Projects             Payment System v2                         |
|  [Upload doc] [Generate Model] [Export]                                   |
+----------+----------------------------------------------------------------+
| Sidebar  | Project Dashboard                                              |
| (project)|                                                                 |
|          | +-------------------------------------------------------+     |
| Overview | | Pipeline Progress                                     |     |
| Documents | |                                                       |     |
| Requiremts| | Pending         In Progress         Completed        |     |
| Decisions | | [ ] Upload    [ ] Parse   [ ] Requirements[          |     |
| Architecte | | [ ] Decisions [ ] Model    [ ] Tech Recs           |     |
| Technology | | [ ] Validate  [ ] Quality  [ ] Export               |     |
| Validatio | |  d0     d1      d2      d3      d4      d5      d6  |     |
| Quality   | |                                                       |     |
| Export    | +-------------------------------------------------------+     |
| Settings|                                                                     |
|          | +---------------------------+ +---------------------------+     |
|          | | Quick Stats               | | Recent Findings           |     |
|          | +---------------------------+ +---------------------------+     |
|          | | Requirements  | 28       | | Conflict: Payment/Order   |     |
|          | | Conflicts     | 4        | |   boundaries overlap      |     |
|          | | Ambiguities   | 3        | |                           |     |
|          | | Decisions     | 12       | | Risk: High coupling in    |     |
|          | | Model         | v1.3     | |   Payment-Ledger flow     |     |
|          | | Validation    | 78/100   | |                           |     |
|          | | Quality       | 82/100   | | Rec: PostgreSQL for       |     |
|          | +---------------------------+ |   storage layer           |     |
|          |                               +---------------------------+     |
|          | +-------------------------------------------------------+     |
|          | | Recommended next step: Make a decision on requirements |     |
|          | | Action: [Go to Decisions] [View Requirements]          |     |
|          | +-------------------------------------------------------+     |
|          |                                                                 |
|          | Last activity: Today 2:30 PM - Alex parsed SRS_v2.pdf        |
+----------+-----------------------------------------------------------------+
```

### Layout dimensions

- Project sidebar: 200px (narrower than main sidebar)
- Pipeline progress bar: full width, ~80px height
- Stats and Findings: side-by-side, 50% each
- Recommended next step: full width callout card

### Content hierarchy

1. Header: back button, project name, action buttons
2. Pipeline progress: most important status visualization
3. Quick stats row: important numbers at a glance
4. Recent findings: key issues need attention
5. Recommended next step: contextual guidance

### Pipeline progress step dimensions

Each bullet is ~40px wide with a connecting line. 11 steps total. At 1200px viewport: ~100px per step step.

## 3. Quality overview

```
+---------------------------------------------------------------------------+
| Quality Assessment                                           [Evaluate]  |
+--------------------+------------------------------------------------------+
|                    | Score Gauge                                          |
|                    |                                                       |
|                    |        __                                            |
|                    |      /   \                                           |
|                    |    /   82  \                                         |
|                    |   |   Good   |                                       |
|                    |    \       /                                         |
|                    |      \___/                                           |
|                    |                                                       |
|                    | +-------------------+ +-------------------+         |
|                    | | Performance       | | Usability         |         |
|                    | | 81/100            | | 90/100            |         |
|                    | | [=====- ]         | | [========-]       |         |
|                    | +-------------------+ +-------------------+         |
|                    | +-------------------+ +-------------------+         |
|                    | | Maintainability   | | Extensibility     |         |
|                    | | 87/100            | | 76/100            |         |
|                    | | [========-]       | | [=======-]        |         |
|                    | +-------------------+ +-------------------+         |
+--------------------+------------------------------------------------------+
| Trend (line chart)                                                        |
|                                                                           |
|   90 +                                                                   |
|     |        /\      /\      /\                                            |
|   80 +   /\ /  \  /\/  \  /\/  \  /\                                    |
|     |  /  \/    \/      \/      \/  \                                    |
|   70 +/                                   \                               |
|     |                                       \                             |
|   60 +----------------------------------------------                     |
|      Jan    Feb    Mar    Apr    May    Jun                                |
|                                                                           |
|  Line A: Performance | Line B: Usability | Line C: Maint | Line D: Ext  |
+--------------------+------------------------------------------------------+
| Recommendations                                                            |
|                                                                           |
| Priority | Recommendation                | Impact | Status                |
| High     | Reduce HTML misuse            | Medium | Open                  |
| Medium   | Increase test coverage        | High   | In progress          |
| Low      | Improve module boundaries     | Low    | Triaged               |
|                                                                           |
+---------------------------------------------------------------------------+
```

### Layout dimensions

- Score gauge: centered at top, ~200x200px
- 4 metric cards: 2x2 grid, each ~200x180px
- Trend chart: full width, ~300px height
- Recommendations table: full width

### Content hierarchy

1. Header: page title + [Evaluate] action button
2. Large score gauge: most prominent visual
3. Metric cards: quick comparison across 4 dimensions
4. Trend chart: change over time
5. Recommendations: actionable items prioritized

## 4. Empty state wireframes

### Empty Dashboard

```
+------------------------+           +----------------------+
|                        |           |                      |
|   [Welcome icon]       |           |   [Upload icon]      |
|                        |           |                      |
|   Welcome to           |           |   No documents       |
|   AutoArchAI           |           |   uploaded yet       |
|                        |           |                      |
|   Create your first    |           |   Drop your SRS      |
|   project to get       |           |   files here or       |
|   started              |           |   click to browse     |
|                        |           |                      |
|   [Create Project]     |           |   [Upload Document]  |
|                        |           |                      |
+------------------------+           +----------------------+

+------------------------+           +----------------------+
|                        |           |                      |
|   [Graph icon]         |           |   [Clipboard icon]   |
|                        |           |                      |
|   No architecture      |           |   No quality         |
|   model yet            |           |   assessments yet    |
|                        |           |                      |
|   Upload document      |           |   Complete the       |
|   and parse to get     |           |   pipeline to get    |
|   started              |           |   quality report     |
|                        |           |                      |
|   [Upload Document]    |           |   [View Pipeline]   |
|                        |           |                      |
+------------------------+           +----------------------+
```

## 5. Responsive behavior

### Tablet (768px - 1024px)
- Sidebar collapses to icon-only
- Dashboard cards stack vertically (2 columns)
- Project tri-pane layout becomes single scrollable column
- Graph visualization reduces toolbar to overflow menu

### Mobile (<768px)
- Sidebar becomes bottom tab bar
- Data tables switch to card layout
- Header actions go into overflow menu
- Forms become full-width single column
- Graph goes full screen with swipe gestures
