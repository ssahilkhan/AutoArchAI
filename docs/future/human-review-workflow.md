# Human Review Workflow Design

**Status:** Design only — Not yet implemented
**Target:** v10.0.0 or later
**Last updated: v8.1.0**

---

## Current State

Architecture decisions in AutoArchAI are fully automated:

```
Requirements → Rules + AI → Conflict Resolution → Decision (PROPOSED)
```

All decisions start with status `PROPOSED` and are never modified without creating a new version. There is no mechanism for human review, approval, rejection, or modification.

---

## Proposed Workflow

### Overview

```
Software Requirements
        │
        ▼
┌─────────────────────┐
│  RIM (Parse)         │  Deterministic extraction
└─────────┬───────────┘
          │
          ▼
┌─────────────────────┐
│  HRRE (Reason)       │  AI-assisted analysis (optional)
└─────────┬───────────┘
          │
          ▼
┌─────────────────────┐
│  ESADE (Decide)      │  Rule engine + conflict resolution
└─────────┬───────────┘
          │
          ▼
┌─────────────────────┐
│  Human Review        │  ★ NEW STAGE
│                      │
│  ┌─────────────────┐ │
│  │ Review Queue     │ │  Pending decisions awaiting review
│  └────────┬────────┘ │
│           │          │
│  ┌────────▼────────┐ │
│  │ Review Decision  │ │
│  │                  │ │
│  │  ○ Approve       │ │  Accept decision as-is
│  │  ○ Reject        │ │  Reject with reason
│  │  ○ Modify        │ │  Change parameters
│  └────────┬────────┘ │
│           │          │
│  ┌────────▼────────┐ │
│  │ Review Comments  │ │  Structured feedback
│  └─────────────────┘ │
└─────────┬───────────┘
          │
          ▼
┌─────────────────────┐
│  Final Decision      │  APPROVED / REJECTED / MODIFIED
└─────────┬───────────┘
          │
          ▼
┌─────────────────────┐
│  IAME (Model)        │  Architecture modeling
└─────────────────────┘
```

### Decision Statuses

| Status | Description |
|--------|-------------|
| `PROPOSED` | Initial state after ESADE generation |
| `PENDING_REVIEW` | Assigned to a reviewer |
| `APPROVED` | Human reviewer approved the decision |
| `REJECTED` | Human reviewer rejected the decision |
| `MODIFIED` | Human reviewer modified and approved |
| `SUPERSEDED` | Replaced by a newer decision version |

### Reviewer Roles

| Role | Permissions |
|------|-------------|
| `ARCHITECT` | Can approve, reject, or modify any decision |
| `TECH_LEAD` | Can approve or reject; modification requires architect |
| `REVIEWER` | Can comment and suggest; cannot change status |

---

## Database Schema (Proposed)

```sql
CREATE TABLE decision_reviews (
    id UUID PRIMARY KEY,
    decision_id VARCHAR(100) NOT NULL,
    project_id UUID NOT NULL,
    reviewer_id UUID NOT NULL,
    review_status VARCHAR(20) NOT NULL,     -- APPROVED, REJECTED, MODIFIED
    comments TEXT,
    modifications JSONB,                     -- Modified decision parameters
    reviewed_at TIMESTAMP DEFAULT NOW(),
    FOREIGN KEY (decision_id) REFERENCES architecture_decisions(decision_id),
    FOREIGN KEY (project_id) REFERENCES projects(id),
    FOREIGN KEY (reviewer_id) REFERENCES users(id)
);

CREATE TABLE review_workflows (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    decision_id VARCHAR(100) NOT NULL,
    workflow_status VARCHAR(20) NOT NULL,   -- PENDING, IN_REVIEW, COMPLETED
    assigned_reviewer_id UUID,
    required_approvals INTEGER DEFAULT 1,
    current_approvals INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);
```

---

## API Endpoints (Proposed)

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/projects/{id}/decisions/{id}/review` | Submit review |
| GET | `/api/projects/{id}/reviews` | List pending reviews |
| GET | `/api/projects/{id}/decisions/{id}/reviews` | Get review history |
| PUT | `/api/projects/{id}/reviews/{id}` | Update review |
| POST | `/api/projects/{id}/reviews/{id}/approve` | Approve decision |
| POST | `/api/projects/{id}/reviews/{id}/reject` | Reject decision |
| POST | `/api/projects/{id}/reviews/{id}/modify` | Modify and approve |

---

## Review Process

### 1. Decision Submission

After ESADE generates decisions, they enter `PROPOSED` status. A batch operation can move all decisions to `PENDING_REVIEW`.

### 2. Review Assignment

Decisions are assigned to reviewers based on:
- Project role permissions
- Decision priority (CRITICAL decisions require ARCHITECT review)
- Workload balancing (optional)

### 3. Review Execution

Reviewer examines:
- Decision rationale and evidence
- Supporting requirements
- Rule evaluations and conflict resolution notes
- Trade-offs and alternatives
- Impact on other decisions

### 4. Review Outcomes

**Approve:**
- Decision moves to `APPROVED`
- No modifications recorded
- Decision proceeds to IAME

**Reject:**
- Decision moves to `REJECTED`
- Rejection reason required
- Decision does NOT proceed to IAME
- Alternative suggestions encouraged

**Modify:**
- Reviewer specifies parameter changes
- New decision version created with `MODIFIED` status
- Original decision preserved in history
- Modified decision proceeds to IAME

### 5. Batch Operations

- Approve all decisions in a project
- Reject all decisions and re-run ESADE with modified rules
- Export review decisions for audit

---

## Integration with Existing Modules

### ESADE Changes

- Add `reviewStatus` field to `ArchitectureDecision` entity
- Add `REVIEWED` status to `DecisionStatus` enum
- Filter IAME input to only process `APPROVED` or `MODIFIED` decisions

### IAME Changes

- `buildModel()` only processes decisions with `APPROVED` or `MODIFIED` status
- Decision version in model reflects the reviewed version

### AVCE Changes

- Validation report includes review status of contributing decisions
- Unreviewed decisions flagged as risk factor

---

## Future Enhancements

### Parallel Review

Multiple reviewers can review the same decision simultaneously. Final status requires consensus or majority approval.

### Review Templates

Pre-defined review checklists for different decision types:
- Scalability decisions → performance impact checklist
- Security decisions → threat model checklist
- Database decisions → data consistency checklist

### Notification System

- Email/Slack notifications for pending reviews
- Escalation for overdue reviews
- Digest of review activity

### Review Analytics

- Average review time per decision type
- Approval/rejection ratios
- Reviewer workload distribution
- Decision quality correlation with review outcomes

---

*This document describes the proposed human review workflow. Implementation will begin in v10.0.0 or later.*
