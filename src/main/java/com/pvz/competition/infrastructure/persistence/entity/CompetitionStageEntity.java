package com.pvz.competition.infrastructure.persistence.entity;

import com.pvz.competition.domain.model.enums.StageStatus;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "competition_stages")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "stage_type", discriminatorType = DiscriminatorType.STRING)
public class CompetitionStageEntity extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(name = "stage_order", nullable = false)
    private int stageOrder;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StageStatus status = StageStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competition_id")
    private CompetitionEntity competition;

    @Column(name = "advancement_rule_type", length = 50)
    private String advancementRuleType;

    @Column(name = "advancement_rule_config", columnDefinition = "jsonb")
    private String advancementRuleConfig;

    @ManyToMany
    @JoinTable(
            name = "stage_players",
            joinColumns = @JoinColumn(name = "stage_id"),
            inverseJoinColumns = @JoinColumn(name = "player_id")
    )
    private List<PlayerEntity> players = new ArrayList<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getStageOrder() { return stageOrder; }
    public void setStageOrder(int stageOrder) { this.stageOrder = stageOrder; }
    public StageStatus getStatus() { return status; }
    public void setStatus(StageStatus status) { this.status = status; }
    public CompetitionEntity getCompetition() { return competition; }
    public void setCompetition(CompetitionEntity competition) { this.competition = competition; }
    public String getAdvancementRuleType() { return advancementRuleType; }
    public void setAdvancementRuleType(String advancementRuleType) { this.advancementRuleType = advancementRuleType; }
    public String getAdvancementRuleConfig() { return advancementRuleConfig; }
    public void setAdvancementRuleConfig(String advancementRuleConfig) { this.advancementRuleConfig = advancementRuleConfig; }
    public List<PlayerEntity> getPlayers() { return players; }
    public void setPlayers(List<PlayerEntity> players) { this.players = players; }
}
