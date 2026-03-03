-- V1__init_schema.sql
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'VIEWER',
    api_key VARCHAR(255) UNIQUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE environments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    color VARCHAR(10) DEFAULT '#007bff',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE feature_flags (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    key VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    flag_type VARCHAR(50) NOT NULL DEFAULT 'BOOLEAN',
    tags VARCHAR(255)[],
    project VARCHAR(100),
    owner_id UUID REFERENCES users(id),
    archived BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE flag_environments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    flag_id UUID NOT NULL REFERENCES feature_flags(id) ON DELETE CASCADE,
    environment_id UUID NOT NULL REFERENCES environments(id) ON DELETE CASCADE,
    enabled BOOLEAN NOT NULL DEFAULT FALSE,
    rollout_percentage INTEGER NOT NULL DEFAULT 0 CHECK (rollout_percentage BETWEEN 0 AND 100),
    variant_value TEXT,
    rules JSONB DEFAULT '[]',
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_by UUID REFERENCES users(id),
    UNIQUE (flag_id, environment_id)
);

CREATE TABLE targeting_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    flag_environment_id UUID NOT NULL REFERENCES flag_environments(id) ON DELETE CASCADE,
    name VARCHAR(255),
    priority INTEGER NOT NULL DEFAULT 0,
    rule_type VARCHAR(50) NOT NULL,
    attribute VARCHAR(255),
    operator VARCHAR(50),
    values TEXT[],
    variant_value TEXT,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE flag_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    flag_id UUID NOT NULL REFERENCES feature_flags(id),
    environment_id UUID REFERENCES environments(id),
    user_id UUID REFERENCES users(id),
    action VARCHAR(100) NOT NULL,
    old_value JSONB,
    new_value JSONB,
    comment TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE flag_evaluations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    flag_key VARCHAR(255) NOT NULL,
    environment_id UUID NOT NULL REFERENCES environments(id),
    user_context JSONB,
    result_enabled BOOLEAN,
    result_variant TEXT,
    evaluation_reason VARCHAR(100),
    evaluated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Indexes for performance
CREATE INDEX idx_feature_flags_key ON feature_flags(key);
CREATE INDEX idx_feature_flags_project ON feature_flags(project);
CREATE INDEX idx_feature_flags_tags ON feature_flags USING GIN(tags);
CREATE INDEX idx_flag_environments_flag_id ON flag_environments(flag_id);
CREATE INDEX idx_flag_environments_env_id ON flag_environments(environment_id);
CREATE INDEX idx_targeting_rules_flag_env ON targeting_rules(flag_environment_id);
CREATE INDEX idx_audit_logs_flag_id ON flag_audit_logs(flag_id);
CREATE INDEX idx_audit_logs_created ON flag_audit_logs(created_at DESC);
CREATE INDEX idx_evaluations_flag_key ON flag_evaluations(flag_key);
CREATE INDEX idx_evaluations_evaluated_at ON flag_evaluations(evaluated_at DESC);

-- Seed default environments
INSERT INTO environments (id, name, description, color) VALUES
    (gen_random_uuid(), 'development', 'Development environment', '#28a745'),
    (gen_random_uuid(), 'staging', 'Staging environment', '#ffc107'),
    (gen_random_uuid(), 'production', 'Production environment', '#dc3545');

-- Seed default admin user (password: Admin@123)
INSERT INTO users (id, username, email, password, role, api_key) VALUES
    (gen_random_uuid(),
     'admin',
     'admin@featureflags.com',
     '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4J4DmLhMCS',
     'ADMIN',
     'ff_live_' || encode(gen_random_bytes(32), 'hex'));
