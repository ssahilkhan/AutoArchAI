CREATE TYPE decision_priority AS ENUM ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW');
CREATE TYPE decision_status AS ENUM ('PROPOSED', 'ACCEPTED', 'REJECTED', 'SUPERSEDED', 'DEPRECATED');
CREATE TYPE decision_change_type AS ENUM ('CREATED', 'UPDATED', 'SUPERSEDED', 'REJECTED', 'ACCEPTED', 'DEPRECATED');

CREATE TABLE architecture_decisions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id UUID NOT NULL,
    decision_id VARCHAR(255) NOT NULL,
    decision_name VARCHAR(255) NOT NULL,
    reason TEXT NOT NULL,
    supporting_requirements TEXT,
    supporting_rules TEXT,
    supporting_ai_observation TEXT,
    confidence DOUBLE PRECISION NOT NULL,
    priority decision_priority NOT NULL,
    status decision_status NOT NULL DEFAULT 'PROPOSED',
    conflict_resolution_note TEXT,
    version INTEGER NOT NULL DEFAULT 1,
    superseded_by UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_decision_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
);

CREATE TABLE decision_history (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    decision_id VARCHAR(255) NOT NULL,
    project_id UUID NOT NULL,
    version INTEGER NOT NULL,
    snapshot JSONB NOT NULL,
    change_type decision_change_type NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_history_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
);

CREATE TABLE engineering_rules (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    rule_id VARCHAR(255) NOT NULL UNIQUE,
    rule_group VARCHAR(255) NOT NULL,
    priority INTEGER NOT NULL,
    condition_expression TEXT NOT NULL,
    recommendation TEXT NOT NULL,
    rationale TEXT,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_decisions_project_id ON architecture_decisions(project_id);
CREATE INDEX idx_decisions_decision_id ON architecture_decisions(decision_id);
CREATE INDEX idx_decisions_project_active ON architecture_decisions(project_id) WHERE superseded_by IS NULL;
CREATE INDEX idx_history_project_id ON decision_history(project_id);
CREATE INDEX idx_history_decision_id ON decision_history(decision_id);
CREATE INDEX idx_history_created_at ON decision_history(project_id, created_at);
CREATE INDEX idx_rules_group ON engineering_rules(rule_group);
CREATE INDEX idx_rules_enabled ON engineering_rules(enabled) WHERE enabled = TRUE;
