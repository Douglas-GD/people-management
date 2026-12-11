CREATE TABLE employee_events (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL,
    employee_id UUID NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    event_version INTEGER NOT NULL,
    aggregate_version BIGINT NOT NULL,
    payload JSONB NOT NULL,
    correlation_id UUID NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_employee_events_event_id UNIQUE (event_id),
    CONSTRAINT fk_employee_events_employee FOREIGN KEY (employee_id) REFERENCES employees (id),
    CONSTRAINT ck_employee_events_temporal_consistency CHECK (updated_at >= created_at)
);

CREATE INDEX ix_employee_events_employee_id ON employee_events (employee_id);
