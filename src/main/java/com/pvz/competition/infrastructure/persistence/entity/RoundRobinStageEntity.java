package com.pvz.competition.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "round_robin_stages")
@DiscriminatorValue("ROUND_ROBIN")
public class RoundRobinStageEntity extends CompetitionStageEntity {

    private int rounds;

    public int getRounds() { return rounds; }
    public void setRounds(int rounds) { this.rounds = rounds; }
}
