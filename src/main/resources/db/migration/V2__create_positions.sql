CREATE TABLE positions (
    id UUID PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    level VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_positions_title_level UNIQUE (title, level),
    CONSTRAINT ck_positions_level CHECK (level IN ('JUNIOR', 'MID_LEVEL', 'SENIOR')),
    CONSTRAINT ck_positions_temporal_consistency CHECK (updated_at >= created_at)
);
