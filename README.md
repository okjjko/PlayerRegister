# 比赛信息管理系统

场地包含赛道，赛道接受选手报名，支持多种赛制（小组赛 + 淘汰赛组合等），场地/赛道/选手/赛制均可自定义。

## 环境要求

- JDK 17+
- Maven 3.6+（可选，也可直接用 javac 编译）

## 编译与运行

### Maven

```bash
mvn compile
mvn test
```

### 手动编译

```bash
# 编译
find src/main/java -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt

# 运行验证程序
java -ea -cp out com.pvz.competition.CompetitionVerification
```

## 项目结构

```
src/main/java/com/pvz/competition/
├── Competition.java                  # 赛事聚合根
├── CompetitionVerification.java      # 验证主程序
├── model/                            # 实体层
│   ├── Venue.java                    # 场地（聚合根）
│   ├── Track.java                    # 赛道
│   ├── Player.java                   # 选手
│   ├── PlayerRegistration.java       # 报名记录
│   ├── Match.java                    # 单场比赛
│   ├── MatchResult.java              # 比赛结果
│   ├── Score.java                    # 成绩
│   └── enums/                        # 枚举定义
│       ├── TrackStatus.java          #   赛道状态
│       ├── RegistrationStatus.java   #   报名状态
│       ├── CompetitionStatus.java    #   赛事状态
│       ├── StageStatus.java          #   阶段状态
│       ├── MatchStatus.java          #   比赛状态
│       ├── MatchFormat.java          #   比赛格式 (BO1/BO3/BO5)
│       └── GroupAssignmentStrategy.java # 分组策略
├── rule/                             # 规则层
│   ├── AdvancementRule.java          #   晋级规则接口
│   ├── TopNRule.java                 #   前N名晋级
│   ├── ScoreThresholdRule.java       #   积分门槛晋级
│   └── BestThirdPlacesRule.java      #   最佳第三名晋级
├── stage/                            # 赛事阶段
│   ├── CompetitionStage.java         #   抽象阶段（模板方法）
│   ├── Group.java                    #   小组
│   ├── GroupStage.java               #   小组赛
│   ├── KnockoutStage.java            #   淘汰赛
│   ├── SwissStage.java               #   瑞士轮（可扩展）
│   └── RoundRobinStage.java          #   循环赛（可扩展）
└── bracket/                          # 对阵树
    ├── BracketTree.java              #   对阵树
    └── BracketNode.java              #   对阵节点
```

## 类关系

```
Venue ◆──* Track ──* PlayerRegistration *── Player
  │                                                  │
  └──* Competition ◆──* CompetitionStage (abstract) ─┘
                              △
            ┌─────────┬───────┴───────┬──────────┐
       GroupStage  KnockoutStage  SwissStage  RoundRobinStage
            │            │
       Group ◆──* Match  BracketTree ◆── BracketNode ── Match
         │
         └──* Track
```

- **◆** 组合关系（生命周期绑定）
- **△** 继承关系
- **─** 关联/依赖

## 设计模式

| 模式 | 应用位置 | 说明 |
|------|----------|------|
| 策略模式 | `AdvancementRule` 及其实现 | 晋级规则可互换（前N名/积分门槛/最佳第三名） |
| 组合模式 | `BracketTree` / `BracketNode` | 递归树表示淘汰赛对阵图 |
| 模板方法 | `CompetitionStage` 抽象类 | 统一阶段生命周期（初始化→排名→晋级→完成） |
| 状态模式 | 各实体的 Status 枚举 | 管理生命周期转换与合法性校验 |

## 使用示例

### 1. 创建场地与赛道

```java
Venue venue = new Venue("V1", "阳光体育馆", "北京市朝阳区");
Track track = venue.addTrack("T1", "赛道A", 10);
```

### 2. 选手报名

```java
Player player = new Player("P1", "张三", "红队", "zhangsan@test.com");
PlayerRegistration reg = track.registerPlayer(player);
reg.confirm();
```

### 3. 创建赛事（小组赛 + 淘汰赛）

```java
Competition comp = new Competition("C1", "超级联赛");

// 小组赛：每组4人，每组前2名晋级
GroupStage groupStage = new GroupStage("小组赛", 1, 4, 2);
groupStage.setAdvancementRule(new TopNRule(2));

// 淘汰赛：BO3
KnockoutStage knockout = new KnockoutStage("淘汰赛", 2);
knockout.setMatchFormat(MatchFormat.BO3);

comp.addStage(groupStage);
comp.addStage(knockout);
```

### 4. 运行赛事

```java
comp.openRegistration();
players.forEach(comp::registerPlayer);
comp.startCompetition();

// 记录小组赛结果...
groupStage.checkCompletion();

// 晋级到淘汰赛
comp.advanceToNextStage();

// 淘汰赛逐场进行...
Player champion = knockout.getChampion();
```

## 赛事执行流程

```
报名 → Competition.startCompetition()
     → 第一个 Stage.initialize(players)
     → 小组赛: 分组 → 分配赛道 → 生成对阵 → 记录成绩 → 排名
     → Stage.getAdvancingPlayers() → 传入下一阶段
     → 淘汰赛: 生成对阵树 → 逐轮比赛 → 胜者晋级
     → 所有 Stage 完成 → 生成最终排名
```

## 扩展点

- **新增赛制**：继承 `CompetitionStage`，实现 `doInitialize()`、`getRankings()`、`isCompleted()`
- **新增晋级规则**：实现 `AdvancementRule` 接口
- **新增分组策略**：在 `GroupAssignmentStrategy` 枚举中添加新值，并在 `GroupStage` 中处理
