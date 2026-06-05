-- 比赛表
CREATE TABLE matches (
    id UUID PRIMARY KEY,
    player1_id UUID REFERENCES players(id),
    player2_id UUID REFERENCES players(id),
    track_id UUID REFERENCES tracks(id),
    format VARCHAR(10) NOT NULL DEFAULT 'BO1',
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    scheduled_time TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 比赛结果表
CREATE TABLE match_results (
    id UUID PRIMARY KEY,
    match_id UUID NOT NULL UNIQUE REFERENCES matches(id) ON DELETE CASCADE,
    winner_id UUID REFERENCES players(id),
    loser_id UUID REFERENCES players(id),
    details TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 成绩表
CREATE TABLE scores (
    id UUID PRIMARY KEY,
    match_result_id UUID NOT NULL REFERENCES match_results(id) ON DELETE CASCADE,
    player_id UUID NOT NULL REFERENCES players(id),
    value DOUBLE PRECISION NOT NULL DEFAULT 0,
    time BIGINT NOT NULL DEFAULT 0,
    rank_num INT NOT NULL DEFAULT 0,
    metadata JSONB,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_matches_player1 ON matches(player1_id);
CREATE INDEX idx_matches_player2 ON matches(player2_id);
CREATE INDEX idx_scores_match_result_id ON scores(match_result_id);
