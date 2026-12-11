CREATE TABLE employees (
    id UUID PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(254) NOT NULL,
    department_id UUID NOT NULL,
    position_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_employees_department FOREIGN KEY (department_id) REFERENCES departments (id),
    CONSTRAINT fk_employees_position FOREIGN KEY (position_id) REFERENCES positions (id),
    CONSTRAINT ck_employees_email_lowercase CHECK (email = LOWER(email)),
    CONSTRAINT ck_employees_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_employees_temporal_consistency CHECK (updated_at >= created_at)
);

CREATE UNIQUE INDEX ux_employees_email_lower ON employees (LOWER(email));
CREATE INDEX ix_employees_department_id ON employees (department_id);
CREATE INDEX ix_employees_position_id ON employees (position_id);
