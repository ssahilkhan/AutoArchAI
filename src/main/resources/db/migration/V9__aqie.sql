-- V9: Architecture Quality Intelligence Engine (AQIE)

-- Enums
CREATE TYPE quality_dimension_aqie AS ENUM (
    'MAINTAINABILITY', 'SCALABILITY', 'RELIABILITY', 'SECURITY',
    'PERFORMANCE_READINESS', 'AVAILABILITY', 'MODULARITY', 'COUPLING',
    'COHESION', 'COMPLEXITY', 'TECHNICAL_DEBT', 'DEPLOYMENT_READINESS',
    'EXTENSIBILITY', 'TESTABILITY'
);
CREATE TYPE debt_category_aqie AS ENUM (
    'ARCHITECTURE', 'CODE', 'TECHNOLOGY', 'SECURITY',
    'PERFORMANCE', 'MAINTAINABILITY'
);
CREATE TYPE debt_severity_aqie AS ENUM ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW');
CREATE TYPE recommendation_priority_aqie AS ENUM ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW');
CREATE TYPE report_format_aqie AS ENUM ('JSON', 'YAML', 'MARKDOWN', 'HTML');
CREATE TYPE evaluation_status_aqie AS ENUM ('RUNNING', 'COMPLETED', 'FAILED');

-- Quality Evaluations (top-level evaluation run)
CREATE TABLE quality_evaluations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id UUID NOT NULL,
    validation_report_id UUID,
    architecture_model_id UUID,
    technology_recommendation_version VARCHAR(50),
    architecture_version VARCHAR(50),
    evaluation_status evaluation_status_aqie NOT NULL DEFAULT 'RUNNING',
    overall_quality_score DOUBLE PRECISION DEFAULT 0.0,
    total_dimensions_evaluated INTEGER NOT NULL DEFAULT 0,
    total_recommendations INTEGER NOT NULL DEFAULT 0,
    total_debt_items INTEGER NOT NULL DEFAULT 0,
    execution_time_ms BIGINT DEFAULT 0,
    error_message TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_quality_evaluations_project ON quality_evaluations(project_id);
CREATE INDEX idx_quality_evaluations_status ON quality_evaluations(evaluation_status);
CREATE INDEX idx_quality_evaluations_created ON quality_evaluations(created_at DESC);

-- Quality Dimension Scores
CREATE TABLE quality_dimension_scores (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    evaluation_id UUID NOT NULL REFERENCES quality_evaluations(id) ON DELETE CASCADE,
    dimension quality_dimension_aqie NOT NULL,
    raw_score DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    weighted_score DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    weight DOUBLE PRECISION NOT NULL DEFAULT 1.0,
    evidence TEXT,
    rule_references TEXT,
    validation_references TEXT,
    technology_references TEXT,
    architecture_references TEXT,
    confidence DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_dimension_scores_evaluation ON quality_dimension_scores(evaluation_id);
CREATE INDEX idx_dimension_scores_dimension ON quality_dimension_scores(dimension);

-- Technical Debt Items
CREATE TABLE quality_debt_items (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    evaluation_id UUID NOT NULL REFERENCES quality_evaluations(id) ON DELETE CASCADE,
    debt_category debt_category_aqie NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    severity debt_severity_aqie NOT NULL DEFAULT 'MEDIUM',
    impact DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    estimated_effort_hours DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    priority recommendation_priority_aqie NOT NULL DEFAULT 'MEDIUM',
    affected_components TEXT,
    evidence TEXT,
    recommendation TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_debt_items_evaluation ON quality_debt_items(evaluation_id);
CREATE INDEX idx_debt_items_category ON quality_debt_items(debt_category);
CREATE INDEX idx_debt_items_severity ON quality_debt_items(severity);

-- Quality Recommendations
CREATE TABLE quality_recommendations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    evaluation_id UUID NOT NULL REFERENCES quality_evaluations(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    reason TEXT NOT NULL,
    expected_improvement DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    affected_dimensions TEXT NOT NULL,
    priority recommendation_priority_aqie NOT NULL DEFAULT 'MEDIUM',
    supporting_evidence TEXT,
    affected_components TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_recommendations_evaluation ON quality_recommendations(evaluation_id);
CREATE INDEX idx_recommendations_priority ON quality_recommendations(priority);

-- Quality Reports (generated snapshots)
CREATE TABLE quality_reports (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    evaluation_id UUID NOT NULL REFERENCES quality_evaluations(id) ON DELETE CASCADE,
    project_id UUID NOT NULL,
    report_format report_format_aqie NOT NULL,
    report_content TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_quality_reports_evaluation ON quality_reports(evaluation_id);
CREATE INDEX idx_quality_reports_project ON quality_reports(project_id);
