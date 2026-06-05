package com.pvz.competition.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "scores")
public class ScoreEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_result_id", nullable = false)
    private MatchResultEntity matchResult;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private PlayerEntity player;

    private double value;

    private long time;

    @Column(name = "rank_num")
    private int rank;

    @Column(columnDefinition = "jsonb")
    private String metadata;

    public MatchResultEntity getMatchResult() { return matchResult; }
    public void setMatchResult(MatchResultEntity matchResult) { this.matchResult = matchResult; }
    public PlayerEntity getPlayer() { return player; }
    public void setPlayer(PlayerEntity player) { this.player = player; }
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
    public long getTime() { return time; }
    public void setTime(long time) { this.time = time; }
    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }
}
