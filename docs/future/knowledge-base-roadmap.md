# Knowledge Base Migration Roadmap

**Status:** Planning — Not yet implemented
**Target:** v10.0.0 or later
**Last updated: v8.1.0**

---

## Current State

AutoArchAI uses three in-memory knowledge bases that are initialized at application startup and lost on restart:

### 1. Architecture Knowledge Base (ESADE)

- **Class:** `com.autoarchai.decision.knowledge.KnowledgeBase`
- **Entries:** 25 architectural patterns across 7 categories
- **Categories:** Architecture patterns, Design patterns, Database patterns, Messaging patterns, Security patterns, Caching patterns, Deployment patterns
- **Storage:** `ConcurrentHashMap<String, KnowledgeEntry>`
- **Lifecycle:** Initialized in constructor, never persisted

### 2. Technology Knowledge Base (ITRE)

- **Class:** `com.autoarchai.itre.knowledge.TechnologyKnowledgeBase`
- **Entries:** Technology entries with ratings (performance, security, scalability, maintainability, maturity, learning curve)
- **Storage:** In-memory map
- **Lifecycle:** Initialized in constructor, never persisted

### 3. Validation Knowledge Base (AVCE)

- **Class:** `com.autoarchai.avce.knowledge.ValidationKnowledgeBase`
- **Entries:** Smell rules (12), compliance rules (10+), compatibility rules (10+), risk rules (8+)
- **Storage:** Loaded from YAML + in-memory cache
- **Lifecycle:** Loaded from `validation-rules.yml` at startup

### 4. Engineering Rules (ESADE)

- **Source:** `src/main/resources/rules/engineering-rules.yml` (16 rules)
- **Runtime:** Loaded by `RuleEngine` from YAML file
- **Database:** `engineering_rules` table also exists but is supplementary

---

## Problems with In-Memory Knowledge Bases

1. **Data loss on restart** — Customizations, additions, or updates are lost
2. **No multi-instance sharing** — Each application instance has its own copy
3. **No versioning** — No history of knowledge base changes
4. **No audit trail** — No record of who added/modified entries
5. **No validation** — No schema enforcement on YAML entries
6. **No A/B testing** — Cannot compare knowledge base versions
7. **Scaling limitation** — Memory-bound, cannot grow beyond heap size

---

## Proposed Migration Strategy

### Phase 1: Database Schema (v10.0.0)

Create database tables for knowledge base storage:

```sql
-- Architecture patterns
CREATE TABLE knowledge_base_entries (
    id UUID PRIMARY KEY,
    entry_type VARCHAR(50) NOT NULL,        -- ARCHITECTURE, DESIGN, DATABASE, etc.
    pattern_name VARCHAR(200) NOT NULL,
    description TEXT,
    use_cases JSONB,
    advantages JSONB,
    disadvantages JSONB,
    trade_offs JSONB,
    related_patterns JSONB,
    version INTEGER DEFAULT 1,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Technology entries
CREATE TABLE technology_entries (
    id UUID PRIMARY KEY,
    technology_name VARCHAR(200) NOT NULL,
    category VARCHAR(50) NOT NULL,
    performance_rating VARCHAR(20),
    security_rating VARCHAR(20),
    scalability_rating VARCHAR(20),
    maintainability_rating VARCHAR(20),
    maturity_level VARCHAR(20),
    learning_curve VARCHAR(20),
    version INTEGER DEFAULT 1,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Validation rules
CREATE TABLE validation_rules (
    id UUID PRIMARY KEY,
    rule_id VARCHAR(50) NOT NULL,
    rule_type VARCHAR(50) NOT NULL,         -- SMELL, COMPLIANCE, COMPATIBILITY, RISK
    name VARCHAR(200) NOT NULL,
    description TEXT,
    detection_algorithm TEXT,
    recommended_fix TEXT,
    severity VARCHAR(20),
    references JSONB,
    enabled BOOLEAN DEFAULT TRUE,
    version INTEGER DEFAULT 1,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Knowledge base versioning
CREATE TABLE knowledge_base_versions (
    id UUID PRIMARY KEY,
    entry_type VARCHAR(50) NOT NULL,
    version INTEGER NOT NULL,
    snapshot JSONB NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT NOW()
);
```

### Phase 2: Repository Layer (v10.0.0)

- `KnowledgeBaseEntryRepository` — CRUD for architecture patterns
- `TechnologyEntryRepository` — CRUD for technology entries
- `ValidationRuleRepository` — CRUD for validation rules
- `KnowledgeBaseVersionRepository` — Version history snapshots

### Phase 3: Service Layer (v10.1.0)

- `KnowledgeBaseService` — Load, query, update knowledge base entries
- `KnowledgeBaseVersioningService` — Track changes, create snapshots, diff versions
- `KnowledgeBaseAdminService` — Admin CRUD operations with validation

### Phase 4: Engine Migration (v10.1.0)

Update engines to load from database instead of in-memory:

- `KnowledgeBase` → `DatabaseBackedKnowledgeBase` (ESADE)
- `TechnologyKnowledgeBase` → `DatabaseBackedTechnologyKnowledgeBase` (ITRE)
- `ValidationKnowledgeBase` → `DatabaseBackedValidationKnowledgeBase` (AVCE)

### Phase 5: Migration Tooling (v10.2.0)

- Import existing YAML knowledge bases into database
- Export database knowledge bases to YAML (backup)
- Diff tool for comparing knowledge base versions
- Admin API for knowledge base management

---

## Backward Compatibility

- YAML files remain as seed data and fallback
- If database is empty, fall back to YAML initialization
- Existing YAML format is preserved for export/import
- No breaking changes to existing APIs

---

## Benefits

| Benefit | Impact |
|---------|--------|
| Persistent storage | Knowledge survives restarts |
| Multi-instance sharing | All instances share one knowledge base |
| Versioning | Track changes over time |
| Audit trail | Know who changed what and when |
| Schema validation | Enforce entry structure |
| A/B testing | Compare knowledge base versions |
| Scalability | No memory bound |
| Admin UI | Future web interface for knowledge management |

---

*This document describes the planned migration strategy. Implementation will begin in v10.0.0 or later.*
