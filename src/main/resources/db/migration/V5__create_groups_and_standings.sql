-- 小组表
CREATE TABLE groups (
    id UUID PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    group_stage_id UUID NOT NULL REFERENCES group_stages(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 小组-选手关联表
CREATE TABLE group_players (
    group_id UUID NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
    player_id UUID NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    PRIMARY KEY (group_id, player_id)
);

-- 小组-赛道关联表
CREATE TABLE group_tracks (
    group_id UUID NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
    track_id UUID NOT NULL REFERENCES tracks(id) ON DELETE CASCADE,
    PRIMARY KEY (group_id, track_id)
);

-- 小组-比赛关联表
CREATE TABLE group_matches (
    group_id UUID NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
    match_id UUID NOT NULL REFERENCES matches(id) ON DELETE CASCADE,
    PRIMARY KEY (group_id, match_id)
);

-- 小组积分表（替代原 Map<Player, Double/Integer>）
CREATE TABLE group_standings (
    id UUID PRIMARY KEY,
    group_id UUID NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
    player_id UUID NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    score DOUBLE PRECISION NOT NULL DEFAULT 0,
    wins INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (group_id, player_id)
);

CREATE INDEX idx_groups_stage_id ON groups(group_stage_id);
CREATE INDEX idx_standings_group_id ON group_standings(group_id);
