# 比赛信息管理系统

场地包含赛道，赛道接受选手报名，支持多种赛制（小组赛 + 淘汰赛组合等），场地/赛道/选手/赛制均可自定义。

## 环境要求

- JDK 17+
- Maven 3.6+
- PostgreSQL 14+
- Node.js 18+（前端开发）

## 后端

### 配置

创建 PostgreSQL 数据库：
```sql
CREATE DATABASE competition_db;
```

配置连接信息（默认使用环境变量）：
```bash
export DB_USERNAME=competition
export DB_PASSWORD=competition
```

### 编译与运行

```bash
mvn spring-boot:run
```

应用启动在 `http://localhost:8080`，Flyway 自动执行数据库迁移。

### 测试

```bash
mvn test
```

## 前端

```bash
cd frontend
npm install
npm run dev
```

前端开发服务器在 `http://localhost:5173`，自动代理 API 到后端。

## REST API

| 路径 | 说明 |
|------|------|
| `GET/POST /api/v1/venues` | 场地 CRUD |
| `POST /api/v1/venues/{id}/tracks` | 添加赛道 |
| `GET/POST /api/v1/players` | 选手 CRUD |
| `POST /api/v1/tracks/{id}/register` | 选手报名 |
| `GET/POST /api/v1/competitions` | 赛事 CRUD |
| `POST /api/v1/competitions/{id}/stages` | 添加阶段 |
| `POST /api/v1/competitions/{id}/start` | 开始赛事 |
| `POST /api/v1/competitions/{id}/advance` | 晋级下一阶段 |
| `GET/POST /api/v1/matches/{id}` | 比赛管理 |

## 项目结构

```
src/main/java/com/pvz/competition/
├── domain/                  纯 Java 领域模型（无框架依赖）
│   ├── model/               实体 + enums/
│   ├── stage/               CompetitionStage 继承体系 + Group
│   ├── bracket/             BracketTree, BracketNode
│   ├── rule/                AdvancementRule 及实现
│   └── Competition.java     赛事聚合根
├── infrastructure/
│   └── persistence/
│       ├── entity/          JPA @Entity
│       ├── repository/      Spring Data JPA
│       └── mapper/          Entity ↔ Domain 转换
├── application/
│   ├── service/             业务编排
│   └── dto/                 请求/响应 DTO
└── interfaces/
    └── rest/                REST Controller + CORS

src/main/resources/
└── db/migration/            Flyway SQL 迁移脚本 (V1-V6)

frontend/                    Vue 3 + TypeScript + Vite + Tailwind CSS
```
