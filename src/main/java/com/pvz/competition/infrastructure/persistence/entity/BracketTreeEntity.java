package com.pvz.competition.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bracket_trees")
public class BracketTreeEntity extends BaseEntity {

    @Column(name = "total_rounds")
    private Integer totalRounds;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "knockout_stage_id", unique = true)
    private KnockoutStageEntity knockoutStage;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "root_node_id")
    private BracketNodeEntity rootNode;

    public Integer getTotalRounds() { return totalRounds; }
    public void setTotalRounds(Integer totalRounds) { this.totalRounds = totalRounds; }
    public KnockoutStageEntity getKnockoutStage() { return knockoutStage; }
    public void setKnockoutStage(KnockoutStageEntity knockoutStage) { this.knockoutStage = knockoutStage; }
    public BracketNodeEntity getRootNode() { return rootNode; }
    public void setRootNode(BracketNodeEntity rootNode) { this.rootNode = rootNode; }
}
