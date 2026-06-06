# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

比赛信息管理系统 (Competition Management System) — Spring Boot 3.3 + PostgreSQL + Vue 3 前后端分离的赛事管理平台。支持自定义场地/赛道/选手，多阶段赛制（小组赛+淘汰赛组合）。

## Build & Run Commands

```bash
# 后端编译
mvn compile

# 后端运行（需 PostgreSQL）
mvn spring-boot:run

# 运行测试
mvn test

# 单个测试类
mvn test -Dtest=CompetitionServiceTest

# 前端开发
cd frontend && npm run dev

# 前端构建
cd frontend && npm run build
```

## Architecture

四层架构，domain 包保持纯净无框架依赖：

```
com.pvz.competition
├── domain/                  (纯 Java，无框架注解)
│   ├── model/               Venue, Track, Player, PlayerRegistration, Match, MatchResult, Score 等实体 + enums/
│   ├── stage/               CompetitionStage 继承体系 + Group
│   ├── bracket/             BracketTree, BracketNode
│   ├── rule/                AdvancementRule 及实现
│   └── Competition.java     赛事聚合根
├── infrastructure/
│   └── persistence/
│       ├── entity/          JPA @Entity（与 domain 一一对应）
│       ├── repository/      Spring Data JPA 接口
│       └── mapper/          Entity ↔ Domain 双向转换
├── application/
│   ├── service/             @Transactional 业务编排
│   ├── dto/request/         入参 DTO（带 @Valid）
│   ├── dto/response/        出参 DTO
│   └── event/               (预留，暂无事件类)
└── interfaces/
    └── rest/                @RestController + CORS + 全局异常处理
```

**Database**: PostgreSQL, Flyway 管理迁移（`src/main/resources/db/migration/`）
**JPA 继承**: `CompetitionStage` 使用 JOINED 策略（`group_stages`, `knockout_stages`, `swiss_stages`, `round_robin_stages`）
**主键**: UUID（原 static counter 已移除）

## API 端点

| 路径前缀 | 说明 |
|----------|------|
| `/api/v1/venues` | 场地 CRUD + 赛道管理（`POST /venues/{id}/tracks`） |
| `/api/v1/players` | 选手 CRUD（含 `DELETE`） |
| `/api/v1/tracks/{id}/register` | 选手报名 |
| `/api/v1/tracks/{trackId}/registrations` | 查询赛道报名列表 |
| `/api/v1/registrations/{id}/confirm` | 确认报名 |
| `/api/v1/registrations/{id}/cancel` | 取消报名 |
| `/api/v1/competitions` | 赛事管理（阶段、开放报名、报名、开始、晋级、排名） |
| `/api/v1/matches` | 比赛管理（查询、开始、记录结果） |

## Design Patterns

- **Strategy**: `AdvancementRule` → `TopNRule`, `ScoreThresholdRule`, `BestThirdPlacesRule`
- **Template Method**: `CompetitionStage` abstract → `initialize()` → `doInitialize()`, `getRankings()`, `isCompleted()`
- **Composite**: `BracketTree` / `BracketNode` — 递归对阵树
- **JOINED Inheritance**: `CompetitionStageEntity` → 4 个子类实体表

## Extensibility

- **新赛制**: 继承 `CompetitionStage` + 新建 JPA 子类 Entity + Flyway 建表
- **新晋级规则**: 实现 `AdvancementRule`，在 `StageMapper.deserializeRule()` 中添加反序列化逻辑
- **新分组策略**: 添加 `GroupAssignmentStrategy` 枚举值

## Key Conventions

- 领域模型（`domain/`）不引入任何 Spring/JPA 注解
- AdvancementRule 持久化为 `rule_type` VARCHAR + `rule_config` JSONB
- BracketNode 使用邻接表（`parent_id`, `left_child_id`, `right_child_id`），加载全树后内存重建
- 所有 API 使用 UUID 标识资源
- 源码编码: UTF-8
