package com.pvz.competition.domain.stage;

import com.pvz.competition.domain.model.Match;
import com.pvz.competition.domain.model.Player;
import com.pvz.competition.domain.model.enums.MatchStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * 循环赛阶段 — 可扩展
 */
public class RoundRobinStage extends CompetitionStage {
    private int rounds;
    private final List<Match> matches = new ArrayList<>();

    public RoundRobinStage(String name, int order, int rounds) {
        super(name, order);
        this.rounds = rounds;
    }

    public int getRounds() { return rounds; }
    public List<Match> getMatches() { return matches; }

    @Override
    protected void doInitialize(List<Player> stagePlayers) {
        matches.clear();
        for (int i = 0; i < stagePlayers.size(); i++) {
            for (int j = i + 1; j < stagePlayers.size(); j++) {
                matches.add(new Match(stagePlayers.get(i), stagePlayers.get(j)));
            }
        }
    }

    @Override
    public List<Player> getRankings() {
        return players;
    }

    @Override
    public boolean isCompleted() {
        return matches.stream().allMatch(m ->
                m.getStatus() == MatchStatus.COMPLETED);
    }

    @Override
    public String toString() {
        return super.toString() + " (循环赛)";
    }
}
