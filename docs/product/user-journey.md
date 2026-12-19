# AutoArchAI User Journey

## 1. User personas

### Persona 1: Alex the Software Architect

Background: 10+ years of experience in software architecture and design. has deep domain knowledge, needs tools to speed up the pipeline from SRS to architecture.

Goals:
- Quickly produce architecture documentation ready for review
- Ensure requirements coverage in the final design
- Validate architectural decisions against requirements
- Reduce manual effort in the early design phase

Pain points:
- hours wasted reading lengthy SRS documents manually
- Struggles to keep track of all requirement conflicts
- Lack of clear, structured decision-making traceability
- manual architecture diagram creation is time-consuming

### Persona 2: Priya the Tech Lead

Background: senior developer with architecture responsibilities, manages a team of 5-10 engineers, oversees multiple projects.

Goals:
- Centralize architecture decision-making across the team
- Provide junior developers with reference architecture models
- Ensure consistency across projects
- Export documentation to share with stakeholders

Pain points:
- team members make undocumented design decisions
- hard to enforce standards and validate before implementation
- too much time creating slides and documents for stakeholders

### Persona 3: Jordan the Developer

Background: mid-level software engineer, occasionally participates in architecture discussions. needs to understand and follow the architecture design.

Goals:
- Quickly understand the architecture of an existing or new project
- View technology recommendations for implementation
- Access the reasoning behind certain decisions

Pain points:
- onboarding onto new projects is slow due to lack of documentation
- unclear how requirements map to code

### Persona 4: Morgan the CTO

Background: CTO of a mid-size tech company. oversees all architecture decisions and technology stack.

Goals:
- Get high-level overview of all active projects
- Ensure no critical risks or quality issues
- Export compliance and validation docs for audits

Pain points:
- no single pane of glass for architecture health
- surprised by quality/validation issues late in a cycle

## 2. Alex's journey (software architect)

### First time

```
Stage 1: Discovery
- Visits the landing page from a blog post
- Reads about the SRS-to-architecture pipeline
- Clicks [Get started]
- Registers with email and password

Stage 2: First Project
- Lands on empty dashboard
- Clicks [Create your first project]
- Enter project name: "Payment system v2"
- Enters brief description
- Clicks [Create]

Stage 3: Upload and Parse
- Landed on empty project overview with suggested next steps
- clicks [Documents] in the sidebar
- Drops the SRS PDF onto the upload area
- Upload completes in seconds
- Clicks [Parse] -- watches the processing status

Stage 4: Requirements
- When parse is successful, a banner appears: "Your document has been parsed"
- Alex clicks [View Requirements]
- Sees a tree of sections and extracted requirements
- remarks: "it found all 38 requirements in 4 sections"
- clicks through the requirements, confirms accuracy

Stage 5: generate architecture
- Alex goes to the [decisions] tab
- Creates a decision: "Payment service split"
- Adds two conflicting requirements to the decision
- Clicks [Create decision]
- Goes to [architecture] tab
- Generates the model
- Sees the interactive graph: payment service, auth gateway, messaging queue
- Clicks a node to see its properties
- validates the model (from the same view)

Stage 6: Complete
- Reviews technology recommendations
- Checks quality assessment: scores are good
- Exports the architecture model as JSON
- first session: ~30 minutes
```

### Daily workflow

```
Morning:
- Login to the app
- Dashboard shows recent projects with pipeline status
- Clicks on yesterday's Payment project
- checks what changed: new conflicts detected in latest parsing

Mid-day:
- upload a new version of the document
- re-parses, sees diff in requirements
- needs to update a decision based on new information
- edits the decision, saves

Afternoon:
- runs a fresh validation
- reviews the report
- exports the architecture model as SVg for a meeting

End of day:
- reviews the pipeline progress bar
- Dashboard shows project is 85% complete
- feels accomplished
```

### Key value moments

1. First successful parse: "It read my whole SRS and extracted everything"
2. First architecture model generation: "It created the full architecture model from reqs"
3. Conflict detection: "It found a conflict I missed"
4. Validation: "Caught a high-risk issue before it went to review"

## 3. Priya's journey (Tech Lead)

### First time

Similar onboarding but she immediately:
- creates 3 projects for her team
- uploads the same SRS to each to test consistency
- invites team members (future)

### Daily workflow

```
- Dashboard shows 5 team projects
- pipeline progress for each project visible from dashboard
- clicks the project that's stuck in validation
- reviews the risk report
- assigns resolution to team member (future)

Mid-week:
- reviews the compatibility matrix across 2 projects
- standardizes tech recommendations

End of week:
- exports architecture for 2 projects for quarterly review
- downloads quality reports
- Brief CTO
```

### Key value moments

1. cross-project comparison: "I can compare architecture decisions"
2. quality/validation: "standardized quality check across all projects"
3. export: "I can generate stakeholder reports in minutes"

## 4. Jordan's journey (developer)

### First time

```
- receives invite to an existing project (future)
- Onboarding: sees the architecture model
- explores the graph, clicks nodes to understand responsibilities
- views technology recommendations: uses this to set up local dev
- checks quality score, sees what needs improvement
- makes first commit based on model understanding
```

### Daily

```
- checks the project page for new decisions
- views the latest architecture model
- sees a new decision about service boundaries
- reads the explanation
- updates their local implementation plan
```

### Key value moments

1. graph visualization: "I can see the complete system in one view"
2. decision explanations: "Now I understand why we chose that approach"

## 5. Morgan's journey (CTO)

### First time

```
- registers with email, sees the dashboard
- surprised by the number of projects
- clicks a project, sees the quality and validation summary
- views a validation report, checks compliance
- asks Priya to start onboarding more teams
```

### Monthly

```
- dashboard visible at a glance: overall health
- checks validation dashboard: sees 2 critical risks across portfolio
- requests full compliance exports for SOC2 submission
- reviews architecture quality trends

Weekly:
- brief glance at dashboard on Monday morning
- checks if any new critical risks
```

### Key value moments

1. dashboard is a central pane of glass: "I can see everything"
2. compliance exports ready: "Saved us a week of prep for the audit"
3. quality trend: "is our architecture getting better or worse?"

## 6. Onboarding flow

```
Step 1: Account creation
- email/password or SSO (future)
- verify email

Step 2: Welcome screen
- Overview of the pipeline
- CTA: Create your first project
- Optional: sample project (future)

Step 3: First pipeline
- guided highlight over the project page
- auto-advances to document upload
- user fills the SRS, sees requirements appear
- encouraged to generate the model

Step 4: Success screen
- "Your first model is ready!"
- options: view it full-screen, see stats, export
- CTA: invite team members (future)

Enablement materials:
- Tooltips on first visit to each page
- We can add a floating help beacon (future)
- sample data to play with (future)
```

## 7. User roles and permissions (future)

| Role | Can|
|---|---|
| Admin | Everything, manage users |
| Architect | create/manage projects, full pipeline |
| Tech Lead | create/manage projects, full pipeline |
| Developer | view projects, view model, view tech recommendations |
| Viewer | view-only access |

## 8. Feature adoption funnel

```
Registered users -> 100%
Created a project -> 70%
Uploaded a document -> 60%
Parsed a document -> 55%
Viewed requirements -> 50%
Created a decision -> 35%
Generated a model -> 45%
Viewed quality -> 30%
Exported -> 25%

Most drop off at decision stage, indicating a UI/UX improvement opportunity.
```
