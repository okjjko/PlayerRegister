-- 对阵树表
CREATE TABLE bracket_trees (
    id UUID PRIMARY KEY,
    total_rounds INT,
    knockout_stage_id UUID UNIQUE REFERENCES knockout_stages(id) ON DELETE CASCADE,
    root_node_id UUID,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 对阵节点表（自引用邻接表）
CREATE TABLE bracket_nodes (
    id UUID PRIMARY KEY,
    round_num INT NOT NULL,
    position INT NOT NULL,
    seeded_player_id UUID REFERENCES players(id),
    match_id UUID UNIQUE REFERENCES matches(id),
    parent_id UUID REFERENCES bracket_nodes(id),
    left_child_id UUID UNIQUE REFERENCES bracket_nodes(id),
    right_child_id UUID UNIQUE REFERENCES bracket_nodes(id),
    bracket_tree_id UUID NOT NULL REFERENCES bracket_trees(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 添加外键：bracket_trees.root_node_id 引用 bracket_nodes(id)
ALTER TABLE bracket_trees
    ADD CONSTRAINT fk_bracket_trees_root_node
    FOREIGN KEY (root_node_id) REFERENCES bracket_nodes(id);

CREATE INDEX idx_bracket_nodes_tree_id ON bracket_nodes(bracket_tree_id);
CREATE INDEX idx_bracket_nodes_parent_id ON bracket_nodes(parent_id);
