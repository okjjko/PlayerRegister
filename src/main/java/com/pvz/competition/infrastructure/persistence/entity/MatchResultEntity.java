package com.pvz.competition.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "match_results")
public class MatchResultEntity extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false, unique = true)
    private MatchEntity match;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_id")
    private PlayerEntity winner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loser_id")
    private PlayerEntity loser;

    @Column(columnDefinition = "TEXT")
    private String details;

    @OneToMany(mappedBy = "matchResult", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ScoreEntity> scores = new ArrayList<>();

    public MatchEntity getMatch() { return match; }
    public void setMatch(MatchEntity match) { this.match = match; }
    public PlayerEntity getWinner() { return winner; }
    public void setWinner(PlayerEntity winner) { this.winner = winner; }
    public PlayerEntity getLoser() { return loser; }
    public void setLoser(PlayerEntity loser) { this.loser = loser; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public List<ScoreEntity> getScores() { return scores; }
    public void setScores(List<ScoreEntity> scores) { this.scores = scores; }
}
