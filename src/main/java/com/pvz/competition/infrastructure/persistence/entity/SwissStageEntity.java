package com.pvz.competition.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "swiss_stages")
@DiscriminatorValue("SWISS")
public class SwissStageEntity extends CompetitionStageEntity {

    @Column(name = "current_round")
    private int currentRound;

    @Column(name = "total_rounds")
    private int totalRounds;

    public int getCurrentRound() { return currentRound; }
    public void setCurrentRound(int currentRound) { this.currentRound = currentRound; }
    public int getTotalRounds() { return totalRounds; }
    public void setTotalRounds(int totalRounds) { this.totalRounds = totalRounds; }
}
