-- 用户表
CREATE TABLE users (
    id UUID PRIMARY KEY,
    display_name VARCHAR(255),
    role VARCHAR(20) NOT NULL DEFAULT 'VIEWER',
    credential VARCHAR(64) UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 权限申请表
CREATE TABLE permission_applications (
    id UUID PRIMARY KEY,
    reason TEXT NOT NULL,
    contact VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    credential VARCHAR(64),
    review_note TEXT,
    reviewed_by UUID REFERENCES users(id),
    reviewed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 预置管理员账户（凭证：ADMIN-00000000000000000000000000000000）
INSERT INTO users (id, display_name, role, credential)
VALUES (
    '00000000-0000-0000-0000-000000000001',
    '管理员',
    'ADMIN',
    'ADMIN-00000000000000000000000000000000'
);
