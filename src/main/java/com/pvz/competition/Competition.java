package com.pvz.competition;

import com.pvz.competition.model.Player;
import com.pvz.competition.model.enums.CompetitionStatus;
import com.pvz.competition.stage.CompetitionStage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 赛事 — 聚合根，由多个有序阶段组成
 */
public class Competition {
    private final String id;
    private String name;
    private CompetitionStatus status;
    private final List<CompetitionStage> stages = new ArrayList<>();
    private final List<Player> registeredPlayers = new ArrayList<>();

    private static int counter = 0;

    public Competition(String id, String name) {
        this.id = id;
        this.name = name;
        this.status = CompetitionStatus.DRAFT;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public CompetitionStatus getStatus() { return status; }
    public List<CompetitionStage> getStages() { return Collections.unmodifiableList(stages); }
    public List<Player> getRegisteredPlayers() { return registeredPlayers; }

    /**
     * 添加阶段（按 order 排序）
     */
    public void addStage(CompetitionStage stage) {
        stages.add(stage);
        stages.sort((s1, s2) -> Integer.compare(s1.getOrder(), s2.getOrder()));
    }

    /**
     * 注册选手到赛事
     */
    public void registerPlayer(Player player) {
        if (status != CompetitionStatus.DRAFT && status != CompetitionStatus.REGISTRATION) {
            throw new IllegalStateException("赛事 " + name + " 状态为 " + status + "，无法注册");
        }
        if (!registeredPlayers.contains(player)) {
            registeredPlayers.add(player);
        }
    }

    /**
     * 开启报名阶段
     */
    public void openRegistration() {
        if (status != CompetitionStatus.DRAFT) {
            throw new IllegalStateException("赛事 " + name + " 状态为 " + status + "，无法开启报名");
        }
        status = CompetitionStatus.REGISTRATION;
    }

    /**
     * 开始赛事 — 初始化第一个阶段
     */
    public void startCompetition() {
        if (stages.isEmpty()) {
            throw new IllegalStateException("赛事 " + name + " 没有配置任何阶段");
        }
        if (registeredPlayers.isEmpty()) {
            throw new IllegalStateException("赛事 " + name + " 没有注册选手");
        }
        status = CompetitionStatus.IN_PROGRESS;
        stages.get(0).initialize(registeredPlayers);
    }

    /**
     * 进入下一阶段
     */
    public void advanceToNextStage() {
        CompetitionStage currentStage = getCurrentStage();
        if (currentStage == null || !currentStage.isCompleted()) {
            throw new IllegalStateException("当前阶段未完成，无法进入下一阶段");
        }

        List<Player> advancingPlayers = currentStage.getAdvancingPlayers();
        int nextIndex = stages.indexOf(currentStage) + 1;

        if (nextIndex >= stages.size()) {
            // 所有阶段完成
            status = CompetitionStatus.COMPLETED;
            return;
        }

        CompetitionStage nextStage = stages.get(nextIndex);
        nextStage.initialize(advancingPlayers);
    }

    /**
     * 获取当前进行中的阶段
     */
    public CompetitionStage getCurrentStage() {
        for (int i = stages.size() - 1; i >= 0; i--) {
            CompetitionStage stage = stages.get(i);
            if (stage.getStatus() != com.pvz.competition.model.enums.StageStatus.PENDING) {
                return stage;
            }
        }
        return null;
    }

    /**
     * 获取最终排名
     */
    public List<Player> getFinalRankings() {
        CompetitionStage lastStage = stages.get(stages.size() - 1);
        return lastStage.getRankings();
    }

    @Override
    public String toString() {
        return name + " [" + status + "] (" + registeredPlayers.size() + "名选手, " + stages.size() + "个阶段)";
    }
}
