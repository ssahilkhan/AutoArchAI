# Decision History and Explanation

## Overview
Every architecture decision is versioned and explainable. The system never overwrites decisions — each generation creates a new snapshot.

## Decision History
- Stored as JSONB snapshots in `decision_history` table
- Each entry records: decision set, timestamp, user, session
- Comparison endpoint computes diff between two most recent snapshots
- Change types: ADDED, REMOVED, MODIFIED

## Decision Explanation
Each decision includes:
- **Reason** — Why this decision was made
- **Evidence** — Supporting data from rules, AI, and requirements
- **Supporting IDs** — Requirement IDs, rule IDs, observations
- **Trade-offs** — Pros and cons
- **Alternatives** — Other patterns considered
- **Confidence** — Overall confidence score
- **Conflict Resolution** — Notes from conflict resolver (if applicable)

## Comparison Output
`DecisionComparison` DTO with:
- `addedDecisions` — New decisions in latest version
- `removedDecisions` — Decisions no longer present
- `modifiedDecisions` — Decisions with changed properties

## Value
- Full audit trail of architecture decisions
- Explainable AI (every recommendation has traceable reasoning)
- Change tracking enables impact analysis
- Research data for comparing decision evolution
