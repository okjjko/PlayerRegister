package com.pvz.competition.rule;

import com.pvz.competition.model.Player;
import java.util.List;

/**
 * 晋级规则策略接口
 */
public interface AdvancementRule {
    /**
     * 根据排名从选手中选出晋级选手
     * @param rankedPlayers 已排序的选手列表（按名次从高到低）
     * @return 晋级的选手列表
     */
    List<Player> getAdvancingPlayers(List<Player> rankedPlayers);
}
