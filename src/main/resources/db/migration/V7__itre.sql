-- ITRE: Intelligent Technology Recommendation Engine

CREATE TYPE technology_category_itre AS ENUM (
    'PROGRAMMING_LANGUAGE', 'FRAMEWORK', 'DATABASE', 'ORM', 'MESSAGING',
    'CACHING', 'API_GATEWAY', 'AUTHENTICATION', 'CLOUD_PROVIDER',
    'CONTAINER_PLATFORM', 'MONITORING', 'LOGGING', 'SEARCH_ENGINE',
    'BUILD_TOOL', 'TESTING_FRAMEWORK', 'FRONTEND', 'CI_CD'
);

CREATE TYPE recommendation_priority_itre AS ENUM (
    'CRITICAL', 'HIGH', 'MEDIUM', 'LOW'
);

CREATE TYPE recommendation_status_itre AS ENUM (
    'PROPOSED', 'ACCEPTED', 'REJECTED', 'SUPERSEDED', 'DEPRECATED'
);

CREATE TYPE compatibility_status_itre AS ENUM (
    'COMPATIBLE', 'INCOMPATIBLE', 'WARNING', 'UNKNOWN'
);

CREATE TYPE performance_rating_itre AS ENUM (
    'LOW', 'MEDIUM', 'HIGH'
);

CREATE TYPE scalability_rating_itre AS ENUM (
    'LOW', 'MEDIUM', 'HIGH'
);

CREATE TYPE maintainability_rating_itre AS ENUM (
    'LOW', 'MEDIUM', 'HIGH'
);

CREATE TYPE security_rating_itre AS ENUM (
    'LOW', 'MEDIUM', 'HIGH'
);

CREATE TYPE learning_curve_itre AS ENUM (
    'EASY', 'MODERATE', 'STEEP'
);

CREATE TYPE maturity_level_itre AS ENUM (
    'EXPERIMENTAL', 'GROWING', 'MATURE', 'LEGACY'
);

CREATE TYPE change_type_itre AS ENUM (
    'CREATED', 'UPDATED', 'SUPERSEDED', 'ACCEPTED', 'REJECTED'
);

-- Main recommendations table
CREATE TABLE technology_recommendations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id UUID NOT NULL,
    model_id UUID NOT NULL,
    technology_name VARCHAR(255) NOT NULL,
    category technology_category_itre NOT NULL,
    reason TEXT NOT NULL,
    confidence DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    priority recommendation_priority_itre NOT NULL DEFAULT 'MEDIUM',
    status recommendation_status_itre NOT NULL DEFAULT 'PROPOSED',
    version INTEGER NOT NULL DEFAULT 1,
    superseded_by UUID,
    supporting_requirement_ids TEXT,
    supporting_decision_ids TEXT,
    supporting_element_ids TEXT,
    supporting_rule_ids TEXT,
    supporting_ai_observation TEXT,
    rule_match_score DOUBLE PRECISION DEFAULT 0.0,
    architecture_consistency_score DOUBLE PRECISION DEFAULT 0.0,
    requirement_confidence_score DOUBLE PRECISION DEFAULT 0.0,
    decision_confidence_score DOUBLE PRECISION DEFAULT 0.0,
    ai_agreement_score DOUBLE PRECISION DEFAULT 0.0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_rec_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    CONSTRAINT fk_rec_model FOREIGN KEY (model_id) REFERENCES architecture_models(id) ON DELETE CASCADE
);

-- Normalized alternatives table
CREATE TABLE recommendation_alternatives (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    recommendation_id UUID NOT NULL,
    technology_name VARCHAR(255) NOT NULL,
    category technology_category_itre NOT NULL,
    rank INTEGER NOT NULL DEFAULT 1,
    pros TEXT,
    cons TEXT,
    trade_offs TEXT,
    when_to_choose TEXT,
    confidence DOUBLE PRECISION DEFAULT 0.0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_alt_recommendation FOREIGN KEY (recommendation_id) REFERENCES technology_recommendations(id) ON DELETE CASCADE
);

-- Normalized explanation table
CREATE TABLE recommendation_explanations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    recommendation_id UUID NOT NULL UNIQUE,
    why TEXT NOT NULL,
    why_not TEXT,
    evidence TEXT,
    trade_offs TEXT,
    architecture_references TEXT,
    engineering_rules TEXT,
    ai_consulted BOOLEAN NOT NULL DEFAULT FALSE,
    ai_recommendation TEXT,
    rule_ai_agreement BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_expl_recommendation FOREIGN KEY (recommendation_id) REFERENCES technology_recommendations(id) ON DELETE CASCADE
);

-- Version history table
CREATE TABLE recommendation_history (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id UUID NOT NULL,
    recommendation_id UUID NOT NULL,
    version INTEGER NOT NULL,
    technology_name VARCHAR(255) NOT NULL,
    category technology_category_itre NOT NULL,
    snapshot JSONB NOT NULL,
    change_type change_type_itre NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_hist_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
);

-- Metrics table
CREATE TABLE recommendation_metrics (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id UUID NOT NULL,
    session_id UUID NOT NULL,
    recommendations_generated INTEGER NOT NULL DEFAULT 0,
    rules_triggered INTEGER NOT NULL DEFAULT 0,
    ai_suggestions_used INTEGER NOT NULL DEFAULT 0,
    alternatives_generated INTEGER NOT NULL DEFAULT 0,
    compatibility_issues INTEGER NOT NULL DEFAULT 0,
    average_confidence DOUBLE PRECISION DEFAULT 0.0,
    execution_time_ms BIGINT DEFAULT 0,
    architecture_model_version INTEGER,
    decision_version INTEGER,
    ai_provider VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_metrics_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
);

-- Indexes for technology_recommendations
CREATE INDEX idx_tech_rec_project_id ON technology_recommendations(project_id);
CREATE INDEX idx_tech_rec_model_id ON technology_recommendations(model_id);
CREATE INDEX idx_tech_rec_category ON technology_recommendations(project_id, category);
CREATE INDEX idx_tech_rec_status ON technology_recommendations(project_id, status);
CREATE INDEX idx_tech_rec_version ON technology_recommendations(project_id, version);
CREATE INDEX idx_tech_rec_project_latest ON technology_recommendations(project_id, version DESC);

-- Indexes for recommendation_alternatives
CREATE INDEX idx_alt_recommendation_id ON recommendation_alternatives(recommendation_id);
CREATE INDEX idx_alt_category ON recommendation_alternatives(recommendation_id, category);

-- Indexes for recommendation_history
CREATE INDEX idx_hist_project_id ON recommendation_history(project_id);
CREATE INDEX idx_hist_recommendation_id ON recommendation_history(recommendation_id);
CREATE INDEX idx_hist_project_version ON recommendation_history(project_id, version);

-- Indexes for recommendation_metrics
CREATE INDEX idx_metrics_project_id ON recommendation_metrics(project_id);
CREATE INDEX idx_metrics_session_id ON recommendation_metrics(session_id);
