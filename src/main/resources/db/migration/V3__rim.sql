CREATE TYPE requirement_type AS ENUM (
    'UNKNOWN', 'FUNCTIONAL', 'NON_FUNCTIONAL', 'BUSINESS_RULE', 'CONSTRAINT',
    'ASSUMPTION', 'INPUT', 'OUTPUT', 'EXTERNAL_SYSTEM', 'GLOSSARY', 'REFERENCE'
);

CREATE TYPE priority AS ENUM (
    'LOW', 'MEDIUM', 'HIGH', 'CRITICAL'
);

CREATE TYPE requirement_status AS ENUM (
    'NEW', 'PARSED', 'VALIDATED', 'REVIEWED'
);

CREATE TYPE relationship_type AS ENUM (
    'DEPENDS_ON', 'USES', 'EXTENDS', 'IMPLEMENTS', 'RELATED_TO'
);

CREATE TABLE requirement_sections (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    document_id UUID NOT NULL,
    section_number VARCHAR(20) NOT NULL,
    section_title TEXT NOT NULL,
    section_level INTEGER NOT NULL,
    parent_section UUID,
    start_page INTEGER,
    end_page INTEGER,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_req_sections_document FOREIGN KEY (document_id) REFERENCES documents(id) ON DELETE CASCADE,
    CONSTRAINT fk_req_sections_parent FOREIGN KEY (parent_section) REFERENCES requirement_sections(id) ON DELETE SET NULL
);

CREATE INDEX idx_req_sections_document_id ON requirement_sections(document_id);
CREATE INDEX idx_req_sections_parent ON requirement_sections(parent_section);
CREATE INDEX idx_req_sections_doc_number ON requirement_sections(document_id, section_number);

CREATE TABLE requirements (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    document_id UUID NOT NULL,
    section_id UUID,
    requirement_type requirement_type NOT NULL,
    requirement_identifier VARCHAR(20) NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    priority priority,
    confidence_score DOUBLE PRECISION,
    page_number INTEGER,
    line_number INTEGER,
    parent_requirement UUID,
    status requirement_status NOT NULL DEFAULT 'NEW',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_requirements_document FOREIGN KEY (document_id) REFERENCES documents(id) ON DELETE CASCADE,
    CONSTRAINT fk_requirements_section FOREIGN KEY (section_id) REFERENCES requirement_sections(id) ON DELETE SET NULL,
    CONSTRAINT fk_requirements_parent FOREIGN KEY (parent_requirement) REFERENCES requirements(id) ON DELETE SET NULL,
    CONSTRAINT uq_requirement_identifier UNIQUE (document_id, requirement_identifier)
);

CREATE INDEX idx_requirements_document_id ON requirements(document_id);
CREATE INDEX idx_requirements_section_id ON requirements(section_id);
CREATE INDEX idx_requirements_type ON requirements(requirement_type);
CREATE INDEX idx_requirements_identifier ON requirements(requirement_identifier);
CREATE INDEX idx_requirements_status ON requirements(status);
CREATE INDEX idx_requirements_parent ON requirements(parent_requirement);
CREATE INDEX idx_requirements_doc_type ON requirements(document_id, requirement_type);
CREATE INDEX idx_requirements_doc_section ON requirements(document_id, section_id);

CREATE TABLE requirement_relationships (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    source_requirement UUID NOT NULL,
    target_requirement UUID NOT NULL,
    relationship_type relationship_type NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_req_rel_source FOREIGN KEY (source_requirement) REFERENCES requirements(id) ON DELETE CASCADE,
    CONSTRAINT fk_req_rel_target FOREIGN KEY (target_requirement) REFERENCES requirements(id) ON DELETE CASCADE,
    CONSTRAINT uq_requirement_relationship UNIQUE (source_requirement, target_requirement, relationship_type)
);

CREATE INDEX idx_req_rel_source ON requirement_relationships(source_requirement);
CREATE INDEX idx_req_rel_target ON requirement_relationships(target_requirement);
CREATE INDEX idx_req_rel_source_target ON requirement_relationships(source_requirement, target_requirement);

CREATE TABLE requirement_keywords (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    requirement_id UUID NOT NULL,
    keyword VARCHAR(100) NOT NULL,
    weight DOUBLE PRECISION NOT NULL DEFAULT 1.0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_req_keywords_requirement FOREIGN KEY (requirement_id) REFERENCES requirements(id) ON DELETE CASCADE,
    CONSTRAINT uq_requirement_keyword UNIQUE (requirement_id, keyword)
);

CREATE INDEX idx_req_keywords_requirement_id ON requirement_keywords(requirement_id);
CREATE INDEX idx_req_keywords_keyword ON requirement_keywords(keyword);
CREATE INDEX idx_req_keywords_req_keyword ON requirement_keywords(requirement_id, keyword);
