CREATE TYPE observation_type AS ENUM (
    'MISSING_REQUIREMENT',
    'AMBIGUOUS_REQUIREMENT',
    'CONFLICTING_REQUIREMENT',
    'DUPLICATE_REQUIREMENT',
    'INCOMPLETE_REQUIREMENT',
    'INCONSISTENT_REQUIREMENT',
    'CROSS_REFERENCE_ISSUE',
    'COMPLETENESS_GAP'
);

CREATE TYPE validation_status AS ENUM ('PENDING', 'PASSED', 'FAILED', 'PARTIAL');

CREATE TABLE reasoning_sessions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    document_id UUID NOT NULL,
    project_id UUID NOT NULL,
    prompt_version VARCHAR(50) NOT NULL,
    ai_provider VARCHAR(50) NOT NULL,
    processing_time_ms BIGINT NOT NULL DEFAULT 0,
    token_usage INTEGER,
    requirements_input_count INTEGER NOT NULL DEFAULT 0,
    validation_status validation_status NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_reasoning_sessions_document FOREIGN KEY (document_id) REFERENCES documents(id) ON DELETE CASCADE,
    CONSTRAINT fk_reasoning_sessions_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
);

CREATE INDEX idx_reasoning_sessions_document_id ON reasoning_sessions(document_id);
CREATE INDEX idx_reasoning_sessions_project_id ON reasoning_sessions(project_id);
CREATE INDEX idx_reasoning_sessions_created_at ON reasoning_sessions(created_at DESC);

CREATE TABLE reasoning_observations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    session_id UUID NOT NULL,
    requirement_id UUID,
    observation_type observation_type NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    reason TEXT NOT NULL,
    evidence TEXT NOT NULL,
    supporting_requirement_ids UUID[] NOT NULL DEFAULT '{}',
    confidence DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    suggestion TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_reasoning_obs_session FOREIGN KEY (session_id) REFERENCES reasoning_sessions(id) ON DELETE CASCADE,
    CONSTRAINT fk_reasoning_obs_requirement FOREIGN KEY (requirement_id) REFERENCES requirements(id) ON DELETE SET NULL
);

CREATE INDEX idx_reasoning_obs_session_id ON reasoning_observations(session_id);
CREATE INDEX idx_reasoning_obs_type ON reasoning_observations(observation_type);
CREATE INDEX idx_reasoning_obs_requirement_id ON reasoning_observations(requirement_id);
