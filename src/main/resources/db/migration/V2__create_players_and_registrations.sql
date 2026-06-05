-- 选手表
CREATE TABLE players (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    team VARCHAR(255),
    contact VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 报名记录表
CREATE TABLE player_registrations (
    id UUID PRIMARY KEY,
    player_id UUID NOT NULL REFERENCES players(id),
    track_id UUID NOT NULL REFERENCES tracks(id),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    seed_rank INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_registrations_player_id ON player_registrations(player_id);
CREATE INDEX idx_registrations_track_id ON player_registrations(track_id);
