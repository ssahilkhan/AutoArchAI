# Suggestions

## Purpose

This directory stores improvement suggestions, feature ideas, and enhancement proposals for AutoArchAI.

Suggestions are **not** implementation plans — they are raw ideas that may be promoted to正式 planning documents in `docs/research/version-N-planning.md` during the appropriate version cycle.

## When to Add a Suggestion

- During code review when a better approach is identified
- During testing when a gap or limitation is discovered
- During research when a new direction emerges
- From user feedback or stakeholder input
- From reading related papers or competing tools

## Expected Format

Each suggestion file should be named:
```
<short-descriptive-name>.md
```

Example: `add-ocr-support.md`, `multi-tenant-isolation.md`

### Required Sections

```markdown
# <Suggestion Title>

**Date:** YYYY-MM-DD
**Author:** <name or "community">
**Priority:** High | Medium | Low
**Complexity:** High | Medium | Low

## Description
What is the suggestion?

## Motivation
Why is this valuable?

## Proposed Approach
How could this be implemented?

## Trade-offs
What are the pros and cons?

## Related
Links to related ADRs, research docs, or version planning.
```

## Lifecycle

1. **Suggestion** — file added to this directory
2. **Review** — discussed during version planning
3. **Promoted** — moved to `docs/research/version-N-planning.md` if accepted
4. **Archived** — file remains here with status updated to "Accepted" or "Rejected"

---

*This directory is intentionally lightweight. Suggestions should be easy to add and easy to triage.*
