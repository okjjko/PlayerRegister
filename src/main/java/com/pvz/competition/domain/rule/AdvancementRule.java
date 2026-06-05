package com.pvz.competition.domain.rule;

import com.pvz.competition.domain.model.Player;
import java.util.List;

/**
 * 晋级规则策略接口
 */
public interface AdvancementRule {
    /**
     * 根据排名从选手中选出晋级选手
     */
    List<Player> getAdvancingPlayers(List<Player> rankedPlayers);
}
