package com.pvz.competition.domain.stage;

import com.pvz.competition.domain.model.Player;
import com.pvz.competition.domain.model.enums.StageStatus;
import com.pvz.competition.domain.rule.AdvancementRule;

import java.util.ArrayList;
import java.util.List;

/**
 * 赛事阶段 — 抽象类，模板方法模式
 */
public abstract class CompetitionStage {
    protected String id;
    protected final String name;
    protected final int order;
    protected StageStatus status;
    protected AdvancementRule advancementRule;
    protected final List<Player> players = new ArrayList<>();

    public CompetitionStage(String name, int order) {
        this.name = name;
        this.order = order;
        this.status = StageStatus.PENDING;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public int getOrder() { return order; }
    public StageStatus getStatus() { return status; }
    public void setStatus(StageStatus status) { this.status = status; }
    public AdvancementRule getAdvancementRule() { return advancementRule; }
    public void setAdvancementRule(AdvancementRule rule) { this.advancementRule = rule; }
    public List<Player> getPlayers() { return players; }

    /**
     * 模板方法：初始化阶段
     */
    public final void initialize(List<Player> stagePlayers) {
        if (status != StageStatus.PENDING) {
            throw new IllegalStateException("阶段 " + name + " 状态为 " + status + "，无法初始化");
        }
        this.players.clear();
        this.players.addAll(stagePlayers);
        doInitialize(stagePlayers);
        this.status = StageStatus.IN_PROGRESS;
    }

    /**
     * 子类实现具体初始化逻辑
     */
    protected abstract void doInitialize(List<Player> players);

    /**
     * 获取当前阶段的排名
     */
    public abstract List<Player> getRankings();

    /**
     * 获取晋级选手
     */
    public List<Player> getAdvancingPlayers() {
        if (advancementRule == null) {
            throw new IllegalStateException("阶段 " + name + " 未设置晋级规则");
        }
        return advancementRule.getAdvancingPlayers(getRankings());
    }

    /**
     * 检查阶段是否完成
     */
    public abstract boolean isCompleted();

    /**
     * 标记阶段完成
     */
    protected void complete() {
        this.status = StageStatus.COMPLETED;
    }

    @Override
    public String toString() {
        return name + " [阶段" + order + ", " + status + "]";
    }
}
