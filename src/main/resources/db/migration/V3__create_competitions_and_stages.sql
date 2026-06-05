-- 赛事表
CREATE TABLE competitions (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 赛事-选手关联表（多对多）
CREATE TABLE competition_players (
    competition_id UUID NOT NULL REFERENCES competitions(id) ON DELETE CASCADE,
    player_id UUID NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    PRIMARY KEY (competition_id, player_id)
);

-- 赛事阶段基表（JOINED 继承策略）
CREATE TABLE competition_stages (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    stage_order INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    competition_id UUID REFERENCES competitions(id) ON DELETE CASCADE,
    advancement_rule_type VARCHAR(50),
    advancement_rule_config JSONB,
    stage_type VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 阶段-选手关联表（多对多）
CREATE TABLE stage_players (
    stage_id UUID NOT NULL REFERENCES competition_stages(id) ON DELETE CASCADE,
    player_id UUID NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    PRIMARY KEY (stage_id, player_id)
);

-- 小组赛阶段表
CREATE TABLE group_stages (
    id UUID PRIMARY KEY REFERENCES competition_stages(id) ON DELETE CASCADE,
    players_per_group INT,
    tracks_per_group INT,
    assignment_strategy VARCHAR(20) DEFAULT 'RANDOM'
);

-- 淘汰赛阶段表
CREATE TABLE knockout_stages (
    id UUID PRIMARY KEY REFERENCES competition_stages(id) ON DELETE CASCADE,
    round_names JSONB,
    match_format VARCHAR(10) DEFAULT 'BO1'
);

-- 瑞士轮阶段表
CREATE TABLE swiss_stages (
    id UUID PRIMARY KEY REFERENCES competition_stages(id) ON DELETE CASCADE,
    current_round INT DEFAULT 0,
    total_rounds INT
);

-- 循环赛阶段表
CREATE TABLE round_robin_stages (
    id UUID PRIMARY KEY REFERENCES competition_stages(id) ON DELETE CASCADE,
    rounds INT
);

CREATE INDEX idx_stages_competition_id ON competition_stages(competition_id);
