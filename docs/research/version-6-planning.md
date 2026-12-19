# Version 6 Planning

## Goal
After completing v5.0 (ESADE), the next version should address the identified research gaps while adding meaningful functionality.

## Proposed Themes

### Theme A: Cross-Document Analysis
**Priority**: High
**Description**: Extend RIM to detect duplicate, conflicting, and related requirements across multiple documents within the same project.
**Features**:
- Cross-document requirement deduplication
- Cross-document conflict detection
- Cross-document requirement relationships
- Unified requirement view across all project documents

### Theme B: Decision Quality & Metrics
**Priority**: Medium
**Description**: Add quantitative metrics for evaluating architecture decision quality and compare AI providers.
**Features**:
- Decision quality metrics (completeness, consistency, correctness)
- AI provider comparison harness
- Configurable rule/AI weight ratios
- Confidence calibration against expert decisions

### Theme C: Human-in-the-Loop Workflow
**Priority**: High
**Description**: Add human review workflow for architecture decisions before they are finalized.
**Features**:
- Decision review queue (pending/approved/rejected)
- Manual decision editing
- Review comments and annotations
- Approval workflow (single/multi-stage)

### Theme D: Knowledge Base Scale
**Priority**: Low
**Description**: Move knowledge base from in-memory to database-backed storage and expand entries.
**Features**:
- Database-backed knowledge entries
- CRUD operations for knowledge entries
- Expanded catalog (50-100 entries)
- Pattern relationship graph

### Theme E: Performance & Observability
**Priority**: Low
**Description**: Add performance benchmarks, monitoring, and pipeline metrics.
**Features**:
- Pipeline timing metrics
- Performance benchmark suite
- Prometheus/Grafana integration
- Bottleneck identification

## Recommended Scope for v6.0
**Theme A + Theme C** (Cross-Document Analysis + Human-in-the-Loop)

### Justification
1. Cross-document analysis is the most impactful gap — it mirrors real-world multi-document projects
2. Human-in-the-loop validation is the most requested enterprise feature
3. Both build directly on v5.0's decision engine foundation
4. Neither requires new infrastructure or providers

### Excluded for v6.0
- Theme B (Decision Quality) — requires expert-labeled dataset not available yet
- Theme D (Knowledge Base) — functional but not urgent
- Theme E (Performance) — valuable but premature before scaling requirements exist

## Timeline Estimate (Research Phase)
- Cross-document analysis: 2-3 weeks
- Human-in-the-loop workflow: 2-3 weeks
- Testing and documentation: 1 week
- **Total: 5-7 weeks**

## Database Changes Required
- `V6__cross_document.sql` — cross_document_requirements, cross_document_conflicts tables
- `V6__review.sql` — decision_reviews, review_comments tables
- New enums: `review_status`, `conflict_severity`
