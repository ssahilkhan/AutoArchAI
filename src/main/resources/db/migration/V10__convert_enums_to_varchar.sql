-- Convert PostgreSQL custom enum columns to VARCHAR
-- This allows Hibernate to work with @Enumerated(EnumType.STRING) without casting issues

ALTER TABLE users ALTER COLUMN role TYPE VARCHAR(50);
ALTER TABLE users ALTER COLUMN account_status TYPE VARCHAR(50);

ALTER TABLE projects ALTER COLUMN project_status TYPE VARCHAR(50);

ALTER TABLE documents ALTER COLUMN upload_status TYPE VARCHAR(50);

ALTER TABLE document_metadata ALTER COLUMN processing_status TYPE VARCHAR(50);

ALTER TABLE requirements ALTER COLUMN requirement_type TYPE VARCHAR(50);
ALTER TABLE requirements ALTER COLUMN priority TYPE VARCHAR(50);
ALTER TABLE requirements ALTER COLUMN status TYPE VARCHAR(50);

ALTER TABLE requirement_relationships ALTER COLUMN relationship_type TYPE VARCHAR(50);

ALTER TABLE architecture_decisions ALTER COLUMN priority TYPE VARCHAR(50);
ALTER TABLE architecture_decisions ALTER COLUMN status TYPE VARCHAR(50);

ALTER TABLE decision_history ALTER COLUMN change_type TYPE VARCHAR(50);

ALTER TABLE architecture_elements ALTER COLUMN element_type TYPE VARCHAR(50);

ALTER TABLE architecture_relationships ALTER COLUMN relationship_type TYPE VARCHAR(50);

ALTER TABLE reasoning_sessions ALTER COLUMN validation_status TYPE VARCHAR(50);

ALTER TABLE reasoning_observations ALTER COLUMN observation_type TYPE VARCHAR(50);

ALTER TABLE technology_recommendations ALTER COLUMN category TYPE VARCHAR(50);
ALTER TABLE technology_recommendations ALTER COLUMN priority TYPE VARCHAR(50);
ALTER TABLE technology_recommendations ALTER COLUMN status TYPE VARCHAR(50);

ALTER TABLE recommendation_history ALTER COLUMN category TYPE VARCHAR(50);
ALTER TABLE recommendation_history ALTER COLUMN change_type TYPE VARCHAR(50);

ALTER TABLE recommendation_alternatives ALTER COLUMN category TYPE VARCHAR(50);

ALTER TABLE validation_findings ALTER COLUMN severity TYPE VARCHAR(50);
ALTER TABLE validation_findings ALTER COLUMN category TYPE VARCHAR(50);
ALTER TABLE validation_findings ALTER COLUMN rule_category TYPE VARCHAR(50);

ALTER TABLE validation_runs ALTER COLUMN status TYPE VARCHAR(50);

ALTER TABLE architecture_smells ALTER COLUMN smell_type TYPE VARCHAR(50);
ALTER TABLE architecture_smells ALTER COLUMN severity TYPE VARCHAR(50);

ALTER TABLE validation_compliance_scores ALTER COLUMN principle TYPE VARCHAR(50);

ALTER TABLE risk_assessments ALTER COLUMN risk_category TYPE VARCHAR(50);

ALTER TABLE quality_evaluations ALTER COLUMN evaluation_status TYPE VARCHAR(50);

ALTER TABLE quality_reports ALTER COLUMN report_format TYPE VARCHAR(50);

ALTER TABLE quality_recommendations ALTER COLUMN priority TYPE VARCHAR(50);

ALTER TABLE quality_dimension_scores ALTER COLUMN dimension TYPE VARCHAR(50);

ALTER TABLE quality_debt_items ALTER COLUMN debt_category TYPE VARCHAR(50);
ALTER TABLE quality_debt_items ALTER COLUMN severity TYPE VARCHAR(50);
ALTER TABLE quality_debt_items ALTER COLUMN priority TYPE VARCHAR(50);

-- Drop custom enum types with CASCADE to remove dependent defaults
DROP TYPE IF EXISTS user_role CASCADE;
DROP TYPE IF EXISTS account_status CASCADE;
DROP TYPE IF EXISTS project_status CASCADE;
DROP TYPE IF EXISTS upload_status CASCADE;
DROP TYPE IF EXISTS processing_status CASCADE;
DROP TYPE IF EXISTS requirement_type CASCADE;
DROP TYPE IF EXISTS priority CASCADE;
DROP TYPE IF EXISTS requirement_status CASCADE;
DROP TYPE IF EXISTS relationship_type CASCADE;
DROP TYPE IF EXISTS observation_type CASCADE;
DROP TYPE IF EXISTS validation_status CASCADE;
DROP TYPE IF EXISTS decision_priority CASCADE;
DROP TYPE IF EXISTS decision_status CASCADE;
DROP TYPE IF EXISTS decision_change_type CASCADE;
DROP TYPE IF EXISTS relationship_type_iame CASCADE;
DROP TYPE IF EXISTS element_type_iame CASCADE;
DROP TYPE IF EXISTS technology_category_itre CASCADE;
DROP TYPE IF EXISTS recommendation_priority_itre CASCADE;
DROP TYPE IF EXISTS recommendation_status_itre CASCADE;
DROP TYPE IF EXISTS compatibility_status_itre CASCADE;
DROP TYPE IF EXISTS performance_rating_itre CASCADE;
DROP TYPE IF EXISTS scalability_rating_itre CASCADE;
DROP TYPE IF EXISTS maintainability_rating_itre CASCADE;
DROP TYPE IF EXISTS security_rating_itre CASCADE;
DROP TYPE IF EXISTS learning_curve_itre CASCADE;
DROP TYPE IF EXISTS maturity_level_itre CASCADE;
DROP TYPE IF EXISTS change_type_itre CASCADE;
DROP TYPE IF EXISTS finding_severity_avce CASCADE;
DROP TYPE IF EXISTS validation_category_avce CASCADE;
DROP TYPE IF EXISTS compliance_principle_avce CASCADE;
DROP TYPE IF EXISTS smell_type_avce CASCADE;
DROP TYPE IF EXISTS risk_category_avce CASCADE;
DROP TYPE IF EXISTS rule_category_avce CASCADE;
DROP TYPE IF EXISTS validation_run_status_avce CASCADE;
DROP TYPE IF EXISTS quality_dimension_aqie CASCADE;
DROP TYPE IF EXISTS debt_category_aqie CASCADE;
DROP TYPE IF EXISTS debt_severity_aqie CASCADE;
DROP TYPE IF EXISTS recommendation_priority_aqie CASCADE;
DROP TYPE IF EXISTS report_format_aqie CASCADE;
DROP TYPE IF EXISTS evaluation_status_aqie CASCADE;
