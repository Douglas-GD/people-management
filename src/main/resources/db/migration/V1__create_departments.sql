CREATE TABLE departments (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    cost_center_code VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_departments_cost_center_code UNIQUE (cost_center_code),
    CONSTRAINT ck_departments_temporal_consistency CHECK (updated_at >= created_at)
);

CREATE UNIQUE INDEX ux_departments_name_lower ON departments (LOWER(name));
