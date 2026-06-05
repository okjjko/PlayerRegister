package com.pvz.competition.domain.stage;

import com.pvz.competition.domain.model.Player;

import java.util.List;

/**
 * 瑞士轮阶段 — 可扩展
 */
public class SwissStage extends CompetitionStage {
    private int currentRound;
    private int totalRounds;

    public SwissStage(String name, int order, int totalRounds) {
        super(name, order);
        this.totalRounds = totalRounds;
        this.currentRound = 0;
    }

    public int getCurrentRound() { return currentRound; }
    public void setCurrentRoundVal(int currentRound) { this.currentRound = currentRound; }
    public int getTotalRounds() { return totalRounds; }

    @Override
    protected void doInitialize(List<Player> stagePlayers) {
        this.currentRound = 1;
        // TODO: 实现瑞士轮配对逻辑
    }

    @Override
    public List<Player> getRankings() {
        return players;
    }

    @Override
    public boolean isCompleted() {
        return currentRound > totalRounds;
    }

    @Override
    public String toString() {
        return super.toString() + " (瑞士轮 " + currentRound + "/" + totalRounds + ")";
    }
}
