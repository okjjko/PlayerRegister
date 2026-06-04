package com.pvz.competition.rule;

import com.pvz.competition.model.Player;
import com.pvz.competition.stage.Group;

import java.util.*;

/**
 * 最佳第三名晋级规则 — 从各小组第三名中选出成绩最好的若干名晋级
 */
public class BestThirdPlacesRule implements AdvancementRule {
    private final int numberOfThirdPlaces;
    private final Map<Group, List<Player>> groupRankings;

    public BestThirdPlacesRule(int numberOfThirdPlaces, Map<Group, List<Player>> groupRankings) {
        this.numberOfThirdPlaces = numberOfThirdPlaces;
        this.groupRankings = groupRankings;
    }

    @Override
    public List<Player> getAdvancingPlayers(List<Player> rankedPlayers) {
        // 收集各小组第三名
        List<Player> thirdPlaces = new ArrayList<>();
        for (List<Player> rankings : groupRankings.values()) {
            if (rankings.size() >= 3) {
                thirdPlaces.add(rankings.get(2)); // 第三名（索引2）
            }
        }

        // 按原始排名排序并选出最佳的 numberOfThirdPlaces 个
        thirdPlaces.sort(Comparator.comparingInt(p -> rankedPlayers.indexOf(p)));

        int n = Math.min(numberOfThirdPlaces, thirdPlaces.size());
        return thirdPlaces.subList(0, n);
    }

    @Override
    public String toString() {
        return "最佳" + numberOfThirdPlaces + "个第三名晋级";
    }
}
