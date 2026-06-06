-- 赛事可见性（PUBLIC=公布，所有人可见；PRIVATE=私有，仅创建者和管理员可见）
ALTER TABLE competitions ADD COLUMN visibility VARCHAR(20) NOT NULL DEFAULT 'PRIVATE';
-- 赛事创建者
ALTER TABLE competitions ADD COLUMN creator_id UUID REFERENCES users(id);
