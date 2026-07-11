CREATE TYPE relationship_type_iame AS ENUM (
    'CONTAINS', 'DEPENDS_ON', 'IMPLEMENTS', 'EXTENDS', 'CALLS',
    'READS_FROM', 'WRITES_TO', 'PUBLISHES', 'SUBSCRIBES', 'SECURES',
    'EXPOSES', 'CONNECTS_TO', 'DEPLOYED_ON', 'MAPPED_TO', 'GENERATED_FROM'
);

CREATE TYPE element_type_iame AS ENUM (
    'PROJECT', 'MODULE', 'SERVICE', 'COMPONENT', 'INTERFACE', 'CONTROLLER',
    'REPOSITORY', 'ENTITY', 'VALUE_OBJECT', 'AGGREGATE', 'EVENT',
    'BOUNDED_CONTEXT', 'EXTERNAL_SYSTEM', 'DATABASE', 'API',
    'MESSAGE_QUEUE', 'CACHE', 'SECURITY_BOUNDARY'
);

CREATE TABLE architecture_models (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id UUID NOT NULL,
    model_name VARCHAR(255) NOT NULL,
    description TEXT,
    version INTEGER NOT NULL DEFAULT 1,
    decision_version INTEGER,
    generation_reason TEXT,
    element_count INTEGER NOT NULL DEFAULT 0,
    relationship_count INTEGER NOT NULL DEFAULT 0,
    is_valid BOOLEAN NOT NULL DEFAULT TRUE,
    validation_error_count INTEGER NOT NULL DEFAULT 0,
    snapshot JSONB,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_model_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
);

CREATE TABLE architecture_elements (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    model_id UUID NOT NULL,
    element_type element_type_iame NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    source_decision_id VARCHAR(255),
    source_requirement_id TEXT,
    attributes JSONB,
    metadata JSONB,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_element_model FOREIGN KEY (model_id) REFERENCES architecture_models(id) ON DELETE CASCADE
);

CREATE TABLE architecture_relationships (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    model_id UUID NOT NULL,
    source_element_id UUID NOT NULL,
    target_element_id UUID NOT NULL,
    relationship_type relationship_type_iame NOT NULL,
    description TEXT,
    is_bidirectional BOOLEAN NOT NULL DEFAULT FALSE,
    metadata JSONB,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_relationship_model FOREIGN KEY (model_id) REFERENCES architecture_models(id) ON DELETE CASCADE,
    CONSTRAINT fk_relationship_source FOREIGN KEY (source_element_id) REFERENCES architecture_elements(id) ON DELETE CASCADE,
    CONSTRAINT fk_relationship_target FOREIGN KEY (target_element_id) REFERENCES architecture_elements(id) ON DELETE CASCADE
);

CREATE INDEX idx_models_project_id ON architecture_models(project_id);
CREATE INDEX idx_models_project_version ON architecture_models(project_id, version);
CREATE INDEX idx_models_project_latest ON architecture_models(project_id, version DESC);
CREATE INDEX idx_elements_model_id ON architecture_elements(model_id);
CREATE INDEX idx_elements_type ON architecture_elements(model_id, element_type);
CREATE INDEX idx_elements_name ON architecture_elements(model_id, name);
CREATE INDEX idx_elements_decision ON architecture_elements(source_decision_id);
CREATE INDEX idx_relationships_model_id ON architecture_relationships(model_id);
CREATE INDEX idx_relationships_source ON architecture_relationships(source_element_id);
CREATE INDEX idx_relationships_target ON architecture_relationships(target_element_id);
CREATE INDEX idx_relationships_type ON architecture_relationships(model_id, relationship_type);
