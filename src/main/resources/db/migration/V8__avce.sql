-- V8: Architecture Validation & Compliance Engine (AVCE)

-- Enums
CREATE TYPE finding_severity_avce AS ENUM ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW', 'INFO');
CREATE TYPE validation_category_avce AS ENUM (
    'CLEAN_ARCHITECTURE', 'LAYERED_ARCHITECTURE', 'HEXAGONAL_ARCHITECTURE',
    'MICROSERVICES', 'EVENT_DRIVEN', 'REST_BEST_PRACTICES', 'SECURITY',
    'SCALABILITY', 'MAINTAINABILITY', 'PERFORMANCE', 'RELIABILITY', 'AVAILABILITY',
    'SOLID', 'DRY', 'KISS', 'SEPARATION_OF_CONCERNS', 'DEPENDENCY_INVERSION',
    'SINGLE_RESPONSIBILITY', 'OPEN_CLOSED', 'TECHNOLOGY_COMPATIBILITY',
    'REQUIREMENT_COVERAGE', 'RISK_ASSESSMENT', 'ARCHITECTURE_SMELL',
    'COMPLIANCE_VIOLATION'
);
CREATE TYPE compliance_principle_avce AS ENUM (
    'SOLID', 'CLEAN_ARCHITECTURE', 'DRY', 'KISS', 'SEPARATION_OF_CONCERNS',
    'DEPENDENCY_INVERSION', 'SINGLE_RESPONSIBILITY', 'OPEN_CLOSED',
    'LISKOV_SUBSTITUTION', 'INTERFACE_SEGREGATION'
);
CREATE TYPE smell_type_avce AS ENUM (
    'GOD_COMPONENT', 'CIRCULAR_DEPENDENCY', 'LAYER_VIOLATION', 'ORPHAN_COMPONENT',
    'DUPLICATE_RESPONSIBILITY', 'HIGH_COUPLING', 'LOW_COHESION', 'EXCESSIVE_DEPENDENCIES',
    'MISSING_INTERFACE', 'MISSING_BOUNDARY', 'IMPROPER_DATABASE_ACCESS', 'SHARED_MUTABLE_STATE'
);
CREATE TYPE risk_category_avce AS ENUM (
    'PERFORMANCE', 'SCALABILITY', 'SECURITY', 'AVAILABILITY',
    'MAINTAINABILITY', 'TECHNICAL_DEBT', 'RELIABILITY', 'COMPLIANCE'
);
CREATE TYPE rule_category_avce AS ENUM (
    'ARCHITECTURE', 'SECURITY', 'PERFORMANCE', 'MAINTAINABILITY',
    'RELIABILITY', 'SCALABILITY', 'TECHNOLOGY', 'REQUIREMENTS', 'COMPLIANCE'
);
CREATE TYPE validation_run_status_avce AS ENUM ('RUNNING', 'COMPLETED', 'FAILED');

-- Validation Runs
CREATE TABLE validation_runs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id UUID NOT NULL,
    model_id UUID NOT NULL,
    architecture_version VARCHAR(50),
    recommendation_version VARCHAR(50),
    validation_engine_version VARCHAR(50) NOT NULL DEFAULT '8.0.0',
    execution_time_ms BIGINT DEFAULT 0,
    metrics JSONB,
    finding_count INTEGER NOT NULL DEFAULT 0,
    total_rules_evaluated INTEGER DEFAULT 0,
    avg_rule_eval_time_ms DOUBLE PRECISION DEFAULT 0.0,
    max_rule_eval_time_ms BIGINT DEFAULT 0,
    status validation_run_status_avce NOT NULL DEFAULT 'RUNNING',
    report_id UUID,
    error_message TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_validation_runs_project ON validation_runs(project_id);
CREATE INDEX idx_validation_runs_model ON validation_runs(model_id);
CREATE INDEX idx_validation_runs_status ON validation_runs(status);
CREATE INDEX idx_validation_runs_created ON validation_runs(created_at DESC);

-- Validation Reports
CREATE TABLE validation_reports (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id UUID NOT NULL,
    model_id UUID NOT NULL,
    validation_run_id UUID,
    validation_engine_version VARCHAR(50) NOT NULL DEFAULT '8.0.0',
    architecture_version VARCHAR(50),
    recommendation_version VARCHAR(50),
    total_findings INTEGER NOT NULL DEFAULT 0,
    critical_count INTEGER NOT NULL DEFAULT 0,
    high_count INTEGER NOT NULL DEFAULT 0,
    medium_count INTEGER NOT NULL DEFAULT 0,
    low_count INTEGER NOT NULL DEFAULT 0,
    info_count INTEGER NOT NULL DEFAULT 0,
    overall_compliance_score DOUBLE PRECISION DEFAULT 0.0,
    risk_score DOUBLE PRECISION DEFAULT 0.0,
    coverage_score DOUBLE PRECISION DEFAULT 0.0,
    is_valid BOOLEAN NOT NULL DEFAULT true,
    execution_time_ms BIGINT DEFAULT 0,
    report_snapshot JSONB,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_validation_reports_project ON validation_reports(project_id);
CREATE INDEX idx_validation_reports_model ON validation_reports(model_id);
CREATE INDEX idx_validation_reports_run ON validation_reports(validation_run_id);
CREATE INDEX idx_validation_reports_created ON validation_reports(created_at DESC);

-- Validation Findings
CREATE TABLE validation_findings (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    report_id UUID NOT NULL REFERENCES validation_reports(id) ON DELETE CASCADE,
    finding_id VARCHAR(50) NOT NULL,
    severity finding_severity_avce NOT NULL,
    category validation_category_avce NOT NULL,
    rule_category rule_category_avce,
    rule_id VARCHAR(50),
    description TEXT NOT NULL,
    affected_components TEXT,
    evidence TEXT,
    recommended_fix TEXT,
    confidence DOUBLE PRECISION DEFAULT 1.0,
    element_id UUID,
    relationship_id UUID,
    requirement_ids TEXT,
    decision_ids TEXT,
    element_ids TEXT,
    technology_recommendation_ids TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_validation_findings_report ON validation_findings(report_id);
CREATE INDEX idx_validation_findings_severity ON validation_findings(severity);
CREATE INDEX idx_validation_findings_rule_category ON validation_findings(rule_category);

-- Compliance Scores
CREATE TABLE validation_compliance_scores (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    report_id UUID NOT NULL REFERENCES validation_reports(id) ON DELETE CASCADE,
    principle compliance_principle_avce NOT NULL,
    score DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    max_score DOUBLE PRECISION NOT NULL DEFAULT 100.0,
    total_rules INTEGER NOT NULL DEFAULT 0,
    passed_rules INTEGER NOT NULL DEFAULT 0,
    failed_rules INTEGER NOT NULL DEFAULT 0,
    details TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_compliance_scores_report ON validation_compliance_scores(report_id);

-- Architecture Smells
CREATE TABLE architecture_smells (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    report_id UUID NOT NULL REFERENCES validation_reports(id) ON DELETE CASCADE,
    smell_type smell_type_avce NOT NULL,
    component_name VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    severity finding_severity_avce NOT NULL DEFAULT 'MEDIUM',
    evidence TEXT,
    recommended_fix TEXT,
    element_id UUID,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_architecture_smells_report ON architecture_smells(report_id);
CREATE INDEX idx_architecture_smells_type ON architecture_smells(smell_type);

-- Risk Assessments
CREATE TABLE risk_assessments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    report_id UUID NOT NULL REFERENCES validation_reports(id) ON DELETE CASCADE,
    risk_category risk_category_avce NOT NULL,
    risk_score DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    impact DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    likelihood DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    description TEXT NOT NULL,
    mitigation TEXT,
    affected_components TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_risk_assessments_report ON risk_assessments(report_id);
CREATE INDEX idx_risk_assessments_category ON risk_assessments(risk_category);

-- Requirement Coverage
CREATE TABLE requirement_coverage (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    report_id UUID NOT NULL REFERENCES validation_reports(id) ON DELETE CASCADE,
    requirement_id VARCHAR(50) NOT NULL,
    requirement_title TEXT,
    is_covered BOOLEAN NOT NULL DEFAULT false,
    covered_by_decisions TEXT,
    covered_by_elements TEXT,
    covered_by_technologies TEXT,
    coverage_gaps TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_requirement_coverage_report ON requirement_coverage(report_id);
CREATE INDEX idx_requirement_coverage_covered ON requirement_coverage(is_covered);

-- Technology Compatibility
CREATE TABLE technology_compatibility (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    report_id UUID NOT NULL REFERENCES validation_reports(id) ON DELETE CASCADE,
    technology_a VARCHAR(255) NOT NULL,
    technology_b VARCHAR(255) NOT NULL,
    is_compatible BOOLEAN NOT NULL DEFAULT true,
    compatibility_status VARCHAR(50) NOT NULL DEFAULT 'COMPATIBLE',
    description TEXT,
    recommendation TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_technology_compatibility_report ON technology_compatibility(report_id);
CREATE INDEX idx_technology_compatibility_status ON technology_compatibility(is_compatible);
