CREATE TABLE processed_events (
    id UUID PRIMARY KEY,
    consumer_group VARCHAR(150) NOT NULL,
    event_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_processed_events_consumer_event UNIQUE (consumer_group, event_id),
    CONSTRAINT ck_processed_events_temporal_consistency CHECK (updated_at >= created_at)
);

CREATE INDEX ix_processed_events_event_id ON processed_events (event_id);
