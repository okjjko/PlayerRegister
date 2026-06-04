package com.pvz.competition.rule;

import com.pvz.competition.model.MatchResult;
import com.pvz.competition.model.Player;
import com.pvz.competition.model.Score;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 积分门槛晋级规则 — 积分达到阈值的选手晋级
 */
public class ScoreThresholdRule implements AdvancementRule {
    private final double threshold;
    private final Map<Player, Double> playerScores;

    public ScoreThresholdRule(double threshold, Map<Player, Double> playerScores) {
        this.threshold = threshold;
        this.playerScores = playerScores;
    }

    @Override
    public List<Player> getAdvancingPlayers(List<Player> rankedPlayers) {
        List<Player> advancing = new ArrayList<>();
        for (Player player : rankedPlayers) {
            Double score = playerScores.getOrDefault(player, 0.0);
            if (score >= threshold) {
                advancing.add(player);
            }
        }
        return advancing;
    }

    @Override
    public String toString() {
        return "积分≥" + threshold + "晋级";
    }
}
