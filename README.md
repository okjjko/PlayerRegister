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

## 线上部署（Docker Compose）

项目通过 Docker Compose 部署在 `/root/docker/` 目录下，由服务器上的 Nginx（`/etc/aa_nginx/aa_nginx.conf`）做反向代理。

### 容器架构

```
服务器 Nginx (80)
├── /competition/*  →  前端容器 (localhost:8081)
│                       └── /api/*  →  后端容器 (localhost:8082)
│                                          └── PostgreSQL 容器 (5432)
└── /*               →  其他项目...
```

| 容器 | 端口 | 说明 |
|------|------|------|
| competition-frontend | 127.0.0.1:8081 | Nginx 提供静态文件 + API 代理 |
| competition-backend | 127.0.0.1:8082 | Spring Boot 后端 |
| competition-db | 5432（内部） | PostgreSQL 16，数据持久化到 Docker Volume |

### 更新部署

代码改动后，重新构建并启动：

```bash
cd /root/docker && docker compose up -d --build
```

这一条命令会自动检测变更的镜像，重新构建并替换容器，没改动的容器不受影响。

### 其他常用命令

```bash
# 查看容器状态
cd /root/docker && docker compose ps

# 查看日志
docker compose logs -f                        # 所有服务
docker compose logs -f competition-backend    # 只看后端

# 停止所有服务
docker compose down

# 停止并清除数据库数据（危险！）
docker compose down -v

# 重启单个服务
docker compose restart competition-backend
```

### 涉及的配置文件

| 文件 | 用途 |
|------|------|
| `/root/docker/docker-compose.yml` | 容器编排 |
| `/root/docker/.env` | 环境变量（数据库密码等） |
| `/etc/aa_nginx/aa_nginx.conf` | 服务器 Nginx 路由（`location ^~ /competition/`） |
| `项目根目录/Dockerfile` | 后端镜像构建 |
| `frontend/Dockerfile` | 前端镜像构建 |
| `frontend/nginx.conf` | 前端容器内 Nginx 配置 |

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
