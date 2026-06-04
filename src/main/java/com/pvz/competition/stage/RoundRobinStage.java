package com.pvz.competition.stage;

import com.pvz.competition.model.Player;

import java.util.List;

/**
 * 循环赛阶段 — 可扩展
 */
public class RoundRobinStage extends CompetitionStage {
    private int rounds;
    private final List<com.pvz.competition.model.Match> matches = new java.util.ArrayList<>();

    public RoundRobinStage(String name, int order, int rounds) {
        super(name, order);
        this.rounds = rounds;
    }

    public int getRounds() { return rounds; }
    public List<com.pvz.competition.model.Match> getMatches() { return matches; }

    @Override
    protected void doInitialize(List<Player> stagePlayers) {
        matches.clear();
        // 生成循环赛对阵
        for (int i = 0; i < stagePlayers.size(); i++) {
            for (int j = i + 1; j < stagePlayers.size(); j++) {
                matches.add(new com.pvz.competition.model.Match(stagePlayers.get(i), stagePlayers.get(j)));
            }
        }
    }

    @Override
    public List<Player> getRankings() {
        // TODO: 按积分排名
        return players;
    }

    @Override
    public boolean isCompleted() {
        return matches.stream().allMatch(m ->
                m.getStatus() == com.pvz.competition.model.enums.MatchStatus.COMPLETED);
    }

    @Override
    public String toString() {
        return super.toString() + " (循环赛)";
    }
}
