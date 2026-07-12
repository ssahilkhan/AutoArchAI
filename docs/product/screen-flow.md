# AutoArchAI Screen Flow

## 1. Authentication flow

[Public routes] -> /login -> if authenticated: redirect to dashboard
                           -> else: show LoginForm
                           -> on submit: POST /auth/login
                                  success: store tokens, navigate to /
                                  failure: show error message

                /register -> show RegisterForm
                           -> on submit: POST /auth/register
                                  success: store tokens, navigate to /
                                  failure: show error message

/logout           ->  clear Zustand + React Query cache
                  ->  navigate to /login

Token expired     ->  intercept 401 response
                  ->  POST /auth/refresh with refreshToken
                  ->  on success: retry original request
                  ->  on failure: navigate to /login

## 2. Main navigation

DASHBOARD (/)
   |
   +-- click project card -> /projects/:id
   +-- click [+ New] -> CreateProjectModal -> /projects/:newId
   +-- click [View all] -> /projects

PROJECTS (/projects)
   |
   +-- click row -> /projects/:id
   +-- click [+ New] -> CreateProjectModal -> /projects/:newId
   +-- sort/columns
   +-- pagination
   +-- toggle Active/Archived tab

SETTINGS (/settings) -> ProfileForm, PasswordChange

## 3. Project-level navigation (/:projectId)

PROJECT OVERVIEW (index)
   |
   +-- project name + description
   +-- pipeline progress bar (11 steps)
       cada step clickable
           + completed step: navigate to that page
           + active step: already on that page or relative
           + pending step: toast - complete prior steps
       color: green=done, blue=active, gray=pending, red=error
   +-- quick stats row: 28 reqs | 4 conflicts | 12 decisions
   +-- recent findings list

## 4. Document flow

DOCUMENTS (/documents)
   |
   +-- Initial state: empty state with upload call-to-action
   |
   +-- Upload document:
   |   +-- Click [+New] or drag-and-drop
   |   +-- File picker: accept .pdf, .doc, .docx, .txt
   |   +-- Validation: size <= 50MB, allowed format
   |   +-- POST multipart: api/projects/{id}/documents
   |   +-- Progress: determinate progress bar
   |   +-- Success: refetch documents list + toast
   |   +-- Failure: toast with error message
   |
   +-- Document list:
   |   +-- filename, size, upload date, status badge
   |   +-- Actions: parse, view requirements, delete
   |   +-- Batch: select multiple, delete selected
   |
   +-- Parse document:
       +-- Click [parse]
       +-- POST /documents/{docId}/parse
       +-- UI: show indeterminate progress
       +-- Poll: GET /documents/{docId} every 5 sec
       +-- Success: toast + navigate to /requirements
       +-- Failure: toast + inline error
       +-- while parsing: status badge shows processing

## 5. Requirements flow

REQUIREMENTS (/requirements)
   |
   +-- Triple-pane layout:
   |   +-- left (30%): sections tree
   |   +-- center (40%): current requirement content
   |   +-- right (30%): details, keywords, metadata
   |
   +-- sections tree is interactive:
   |   +-- click section -> filter to that section's requirements
   |   +-- expandable sub-sections
   |
   +-- center pane:
   |   +-- requirement title and ID
   |   +-- statement text
   |   +-- priority, source document/section
   |   +-- conflict/ambiguity indicator
   |   +-- click -> select, fill right pane
   |
   +-- right pane:
       +-- tags/keywords
       +-- related requirement IDs
       +-- issues/duplicates panel (from reasoning)

## 6. Reasoning flow

This is accessed from the requirements view or a separate Reasoning tab:

REASONING
   |
   +-- POST /api/projects/{id}/reason
   |   +-- body: { description: "Analyze payment requirements" }
   |   +-- -> starts a new reasoning session
   |
   +-- Sessions list:
   |   +-- session title, timestamp, status
   |   +-- click -> show session detail
   |
   +-- Session detail:
   |   +-- observations from the reasoning process
   |   +-- list of findings
   |
   +-- Sub-views (tabs):
   |   +-- Ambiguities: text list tied to requirements
   |   +-- Conflicts: conflict descriptions + severity
   |   +-- Issues: issue descriptions
   |   +-- Duplicates: duplicate requirement pairs
   |
   +-- Summary: high-level reasoning summary with counts and recommendations

## 7. Decisions flow

DECISIONS (/decisions)
   |
   +-- Create decision [+New]
   |   +-- POST /decisions
   |   |   body: { decisionName, requirements[], businessRules[], aiObservations[] }
   |   +-- input fields:
   |   |   +-- decision name (required)
   |   |   +-- add requirements (multi-select from existing)
   |   |   +-- add business rules (free text)
   |   |   +-- add AI Observations (free text)
   |   +-- success: refetch list + navigate to decision detail
   |
   +-- Decision list:
   |   +-- decision name, status, impact, date
   |   +-- search/filter options
   |   +-- pagination
   |
   +-- Decision detail:
   |   +-- full content with explanation (GET /explain)
   |   +-- edit decision (PUT)
   |   +-- delete decision
   |
   +-- Compare view:
   |   +-- GET /decisions/compare
   |   +-- side-by-side comparison of selected decisions
   |
   +-- History:
       +-- chronological list of all decisions

## 8. Architecture Model flow

ARCHITECTURE (/architecture)
   |
   +-- Initial: no model yet -> show generate call-to-action
   +-- Generate:
   |   +-- POST /architecture-model (no body)
   |   +-- UI: loading overlay with indeterminate progress
   |   +-- Success: graph appears
   +-- View tabs:
   |   +-- Graph: main interactive graph (react-flow)
   |   +-- Nodes: list of nodes with properties
   |   +-- Edges: list of edges with properties
   |   +-- History: chronological model versions
   |   +-- Validation: inline validation report
   |
   +-- Graph interactions:
   |   +-- Node click: right panel with node detail
   |   +-- Edge click: right panel with edge detail
   |   +-- Zoom/Pan/Fit toolbar
   |   +-- Export button -> download
   |
   +-- Import:
   |   +-- button -> ImportModal
   |   +-- select format (JSON/YAML)
   |   +-- file picker, upload
   |   +-- success: refresh graph
   |
   +-- Export:
       +-- button -> select format (JSON/YAML)
       +-- download file

## 9. Technology Recommendations

TECHNOLOGY (/technology)
   |
   +-- Create:
   |   +-- POST /technology-recommendations
   |   |   body: { recommendationName, aiObservations[] }
   |   +-- success: refetch + show results
   |
   +-- Summary panel:
   |   +-- total count, alternatives count
   |   +-- highlight recommendation
   |
   +-- Tech cards (2-3 column grid):
   |   +-- icon, name, type, strength score
   |   +-- status: recommended/considered/alternative
   |   +-- click -> expand for more
   |
   +-- Compatibility matrix:
   |   +-- grid comparing each tech pair
   |   +-- compatible/incompatible
   |
   +-- Alternatives:
   |   +-- grouped alternative sets (e.g., storage choices)
   |
   +-- History
   +-- Summary
   +-- Export -> download

## 10. Validation flow

VALIDATION (/validation)
   |
   +-- Run now:
   |   +-- POST /validate?modelId=X
   |   +-- UI: loading/progress
   |   +-- Success: refresh reports
   |
   +-- Latest report:
   |   +-- date, score
   |   +-- violation counts by severity
   |   +-- chart (bar: severity vs count)
   |
   +-- Tabs:
   |   +-- Report: full report view
   |   +-- Risks: list with severity levels
   |   +-- Compliance: SOC2, ISO27001 passes/fails
   |   +-- Smells: code smells list
   |   +-- Coverage: coverage metrics
   |   +-- Runs: list of all runs
   |
   +-- Export -> download

## 11. Quality assessment

QUALITY (/quality)
   |
   +-- Evaluate:
   |   +-- POST /quality
   |   +-- loading state
   |   +-- success: refetch
   |
   +-- Score gauge: circular meter 0-100
   |   +-- color gradient red->yellow->green
   |
   +-- Metric cards (4):
   |   Performance Usability Maintainability Extensibility
   |   each: score + label
   |
   +-- Trend chart (line):
   |   +-- X: time (past runs)
   |   +-- Y: score
   |   +-- 4 colored lines
   |
   +-- Recommendations:
   |   +-- priority list with status and impact
   |
   +-- History
   +-- Report (format selection)
   +-- Export

## 12. Full pipeline flow

+----------------+     +----------------+     +----------------+
|   Login/       | --> |   Dashboard    | --> | Create Project |
|   Register     |     +----------------+     +----------------+
+----------------+                                  |
                                                     v
+----------------+     +----------------+     +----------------+
| 1. Upload      | --> | 2. Parse       | --> | 3. Requirements|
|   Documents   |     |   Documents     |     |   Viewer      |
+----------------+     +----------------+     +----------------+
                                                     |
                                                     v
                            +----------------+     +----------------+
                            | 4. Reason      | <-- | Ambiguities    |
                            |   (HRRE)       | <-- | Conflicts      |
                            +----------------+     | Issues/Dups    |
                                  |                 +----------------+
                                  v
                     +----------------+     +----------------+
                     | 5. Decisions   | --> | 6. Architecture|
                     |   (ESADE)     |     |   (IAME)      |
                     +----------------+     +----------------+
                                                     |
                                                     v
+----------------+     +----------------+     +----------------+
| 9. Export      | <-- | 8. Quality    | <-- | 7. Validate    |
|                |     |   (AQIE)      |     |   (AVCE)       |
+----------------+     +----------------+     +----------------+

The user can exit and re-enter at any step. Completed steps stay completed.
Steps are progressively unlocked: each step depends on completion of the previous one.

## State transitions

+--------------------+----------------------------------------------------------+
| Trigger            | Transition                                                |
+--------------------+----------------------------------------------------------|
| Create project     | dashboard -> project overview                             |
| Upload documents   | documents list populated                                  |
| Parse document     | document status: uploaded -> processing -> parsed/error   |
| Parse success      | navigate to requirements                                  |
| Requirements ready | unlock reasoning                                          |
| Decision created   | unlock architecture model                                 |
| Model generated    | unlock technology and validation                          |
| Validation run     | unlock quality                                            |
| Quality evaluated  | unlock export                                             |
| Export complete    | download begins                                            |
+--------------------+----------------------------------------------------------+
