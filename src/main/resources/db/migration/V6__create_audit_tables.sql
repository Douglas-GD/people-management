CREATE TABLE departments_log (
    id UUID PRIMARY KEY,
    original_id UUID NOT NULL,
    event_id UUID NOT NULL,
    operation VARCHAR(20) NOT NULL,
    original_version BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    cost_center_code VARCHAR(50) NOT NULL,
    original_created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    original_updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_departments_log_event_id UNIQUE (event_id),
    CONSTRAINT ck_departments_log_operation CHECK (operation IN ('INSERT', 'UPDATE')),
    CONSTRAINT ck_departments_log_immutable CHECK (created_at = updated_at)
);

CREATE TABLE positions_log (
    id UUID PRIMARY KEY,
    original_id UUID NOT NULL,
    event_id UUID NOT NULL,
    operation VARCHAR(20) NOT NULL,
    original_version BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    level VARCHAR(20) NOT NULL,
    original_created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    original_updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_positions_log_event_id UNIQUE (event_id),
    CONSTRAINT ck_positions_log_operation CHECK (operation IN ('INSERT', 'UPDATE')),
    CONSTRAINT ck_positions_log_immutable CHECK (created_at = updated_at)
);

CREATE TABLE employees_log (
    id UUID PRIMARY KEY,
    original_id UUID NOT NULL,
    event_id UUID NOT NULL,
    operation VARCHAR(20) NOT NULL,
    original_version BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(254) NOT NULL,
    department_id UUID NOT NULL,
    position_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,
    original_created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    original_updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_employees_log_event_id UNIQUE (event_id),
    CONSTRAINT ck_employees_log_operation CHECK (operation IN ('INSERT', 'UPDATE')),
    CONSTRAINT ck_employees_log_immutable CHECK (created_at = updated_at)
);

CREATE TABLE employee_events_log (
    id UUID PRIMARY KEY,
    original_id UUID NOT NULL,
    event_id UUID NOT NULL,
    operation VARCHAR(20) NOT NULL,
    original_event_id UUID NOT NULL,
    employee_id UUID NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    event_version INTEGER NOT NULL,
    aggregate_version BIGINT NOT NULL,
    payload JSONB NOT NULL,
    correlation_id UUID NOT NULL,
    original_created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    original_updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_employee_events_log_event_id UNIQUE (event_id),
    CONSTRAINT ck_employee_events_log_operation CHECK (operation IN ('INSERT', 'UPDATE')),
    CONSTRAINT ck_employee_events_log_immutable CHECK (created_at = updated_at)
);
