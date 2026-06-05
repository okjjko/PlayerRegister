package com.pvz.competition.infrastructure.persistence.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pvz.competition.domain.model.enums.GroupAssignmentStrategy;
import com.pvz.competition.domain.model.enums.MatchFormat;
import com.pvz.competition.domain.rule.AdvancementRule;
import com.pvz.competition.domain.rule.TopNRule;
import com.pvz.competition.domain.stage.*;
import com.pvz.competition.infrastructure.persistence.entity.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class StageMapper {

    private final PlayerMapper playerMapper;
    private final MatchMapper matchMapper;
    private final VenueMapper venueMapper;
    private final ObjectMapper objectMapper;

    public StageMapper(PlayerMapper playerMapper, MatchMapper matchMapper,
                       VenueMapper venueMapper, ObjectMapper objectMapper) {
        this.playerMapper = playerMapper;
        this.matchMapper = matchMapper;
        this.venueMapper = venueMapper;
        this.objectMapper = objectMapper;
    }

    /**
     * 将阶段实体转换为领域对象（不含完整子结构，由 Service 按需加载）
     */
    public CompetitionStage toDomain(CompetitionStageEntity entity) {
        if (entity == null) return null;

        CompetitionStage stage;
        if (entity instanceof GroupStageEntity gse) {
            stage = toGroupStageDomain(gse);
        } else if (entity instanceof KnockoutStageEntity kse) {
            stage = toKnockoutStageDomain(kse);
        } else if (entity instanceof SwissStageEntity sse) {
            SwissStage swiss = new SwissStage(entity.getName(), entity.getStageOrder(), sse.getTotalRounds());
            swiss.setCurrentRoundVal(sse.getCurrentRound());
            stage = swiss;
        } else if (entity instanceof RoundRobinStageEntity rse) {
            stage = new RoundRobinStage(entity.getName(), entity.getStageOrder(), rse.getRounds());
        } else {
            throw new IllegalArgumentException("未知的阶段类型: " + entity.getClass());
        }

        stage.setId(entity.getId().toString());
        stage.setStatus(entity.getStatus());
        if (entity.getPlayers() != null) {
            stage.getPlayers().addAll(playerMapper.toDomainList(entity.getPlayers()));
        }
        return stage;
    }

    private GroupStage toGroupStageDomain(GroupStageEntity entity) {
        GroupStage gs = new GroupStage(
                entity.getName(),
                entity.getStageOrder(),
                entity.getPlayersPerGroup() != null ? entity.getPlayersPerGroup() : 4,
                entity.getTracksPerGroup() != null ? entity.getTracksPerGroup() : 1
        );
        gs.setAssignmentStrategy(
                entity.getAssignmentStrategy() != null ? entity.getAssignmentStrategy() : GroupAssignmentStrategy.RANDOM
        );

        // 重建小组
        for (GroupEntity ge : entity.getGroups()) {
            Group group = new Group(ge.getName());
            group.setId(ge.getId().toString());
            group.getPlayers().addAll(playerMapper.toDomainList(ge.getPlayers()));
            for (var trackEntity : ge.getTracks()) {
                group.addTrack(venueMapper.toTrackDomain(trackEntity, null));
            }
            for (var matchEntity : ge.getMatches()) {
                group.getMatches().add(matchMapper.toDomain(matchEntity));
            }
            // 重建积分
            for (var standing : ge.getStandings()) {
                var player = playerMapper.toDomain(standing.getPlayer());
                group.setPlayerScore(player, standing.getScore());
                group.setPlayerWins(player, standing.getWins());
            }
            gs.getGroups().add(group);
        }
        return gs;
    }

    private KnockoutStage toKnockoutStageDomain(KnockoutStageEntity entity) {
        KnockoutStage ks = new KnockoutStage(entity.getName(), entity.getStageOrder());
        ks.setMatchFormat(entity.getMatchFormat() != null ? entity.getMatchFormat() : MatchFormat.BO1);
        // bracket 由 BracketMapper 按需加载
        return ks;
    }

    // === Entity builders (domain → entity) ===

    public GroupStageEntity toGroupStageEntity(GroupStage domain) {
        GroupStageEntity entity = new GroupStageEntity();
        if (domain.getId() != null) {
            entity.setId(UUID.fromString(domain.getId()));
        }
        entity.setName(domain.getName());
        entity.setStageOrder(domain.getOrder());
        entity.setStatus(domain.getStatus());
        entity.setPlayersPerGroup(domain.getPlayersPerGroup());
        entity.setTracksPerGroup(domain.getTracksPerGroup());
        entity.setAssignmentStrategy(domain.getAssignmentStrategy());
        setRuleConfig(entity, domain.getAdvancementRule());
        return entity;
    }

    public KnockoutStageEntity toKnockoutStageEntity(KnockoutStage domain) {
        KnockoutStageEntity entity = new KnockoutStageEntity();
        if (domain.getId() != null) {
            entity.setId(UUID.fromString(domain.getId()));
        }
        entity.setName(domain.getName());
        entity.setStageOrder(domain.getOrder());
        entity.setStatus(domain.getStatus());
        entity.setMatchFormat(domain.getMatchFormat());
        setRuleConfig(entity, domain.getAdvancementRule());
        return entity;
    }

    private void setRuleConfig(CompetitionStageEntity entity, AdvancementRule rule) {
        if (rule == null) return;
        try {
            if (rule instanceof TopNRule topN) {
                entity.setAdvancementRuleType("TOP_N");
                entity.setAdvancementRuleConfig(objectMapper.writeValueAsString(
                        Map.of("topN", topN.getTopN())));
            } else if (rule instanceof com.pvz.competition.domain.rule.ScoreThresholdRule st) {
                entity.setAdvancementRuleType("SCORE_THRESHOLD");
                entity.setAdvancementRuleConfig(objectMapper.writeValueAsString(
                        Map.of("threshold", st.getThreshold())));
            } else if (rule instanceof com.pvz.competition.domain.rule.BestThirdPlacesRule bt) {
                entity.setAdvancementRuleType("BEST_THIRD_PLACES");
                entity.setAdvancementRuleConfig(objectMapper.writeValueAsString(
                        Map.of("numberOfThirdPlaces", bt.getNumberOfThirdPlaces())));
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化晋级规则失败", e);
        }
    }

    /**
     * 从数据库存储的 rule_type + rule_config 反序列化为 AdvancementRule
     */
    public AdvancementRule deserializeRule(String ruleType, String ruleConfig) {
        if (ruleType == null) return null;
        try {
            JsonNode config = ruleConfig != null ? objectMapper.readTree(ruleConfig) : null;
            return switch (ruleType) {
                case "TOP_N" -> new TopNRule(config != null ? config.get("topN").asInt() : 2);
                // ScoreThresholdRule 和 BestThirdPlacesRule 需要运行时数据，由 Service 层重建
                default -> null;
            };
        } catch (JsonProcessingException e) {
            throw new RuntimeException("反序列化晋级规则失败", e);
        }
    }
}
