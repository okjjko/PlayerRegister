package com.pvz.competition.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "group_standings",
       uniqueConstraints = @UniqueConstraint(columnNames = {"group_id", "player_id"}))
public class GroupStandingEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private GroupEntity group;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private PlayerEntity player;

    private double score;

    private int wins;

    public GroupEntity getGroup() { return group; }
    public void setGroup(GroupEntity group) { this.group = group; }
    public PlayerEntity getPlayer() { return player; }
    public void setPlayer(PlayerEntity player) { this.player = player; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    public int getWins() { return wins; }
    public void setWins(int wins) { this.wins = wins; }
}
