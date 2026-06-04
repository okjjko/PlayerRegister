package com.pvz.competition.rule;

import com.pvz.competition.model.Player;
import java.util.List;

/**
 * 前N名晋级规则
 */
public class TopNRule implements AdvancementRule {
    private final int topN;

    public TopNRule(int topN) {
        if (topN <= 0) throw new IllegalArgumentException("topN 必须 > 0");
        this.topN = topN;
    }

    @Override
    public List<Player> getAdvancingPlayers(List<Player> rankedPlayers) {
        int n = Math.min(topN, rankedPlayers.size());
        return rankedPlayers.subList(0, n);
    }

    @Override
    public String toString() {
        return "前" + topN + "名晋级";
    }
}
