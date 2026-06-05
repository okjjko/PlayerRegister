package com.pvz.competition.infrastructure.persistence.entity;

import com.pvz.competition.domain.model.enums.RegistrationStatus;
import jakarta.persistence.*;

@Entity
@Table(name = "player_registrations")
public class PlayerRegistrationEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private PlayerEntity player;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "track_id", nullable = false)
    private TrackEntity track;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RegistrationStatus status = RegistrationStatus.PENDING;

    @Column(name = "seed_rank")
    private int seedRank;

    public PlayerEntity getPlayer() { return player; }
    public void setPlayer(PlayerEntity player) { this.player = player; }
    public TrackEntity getTrack() { return track; }
    public void setTrack(TrackEntity track) { this.track = track; }
    public RegistrationStatus getStatus() { return status; }
    public void setStatus(RegistrationStatus status) { this.status = status; }
    public int getSeedRank() { return seedRank; }
    public void setSeedRank(int seedRank) { this.seedRank = seedRank; }
}
