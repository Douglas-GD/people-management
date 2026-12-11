ALTER TABLE outbox_events
    ADD COLUMN source VARCHAR(100),
    ADD COLUMN occurred_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN causation_id UUID;

UPDATE outbox_events
SET source = 'employee',
    occurred_at = created_at
WHERE source IS NULL
   OR occurred_at IS NULL;

ALTER TABLE outbox_events
    ALTER COLUMN source SET NOT NULL,
    ALTER COLUMN occurred_at SET NOT NULL;
