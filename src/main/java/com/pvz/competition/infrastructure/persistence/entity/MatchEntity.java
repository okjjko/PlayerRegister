package com.pvz.competition.infrastructure.persistence.entity;

import com.pvz.competition.domain.model.enums.MatchFormat;
import com.pvz.competition.domain.model.enums.MatchStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
public class MatchEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player1_id")
    private PlayerEntity player1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player2_id")
    private PlayerEntity player2;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "track_id")
    private TrackEntity track;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MatchFormat format = MatchFormat.BO1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MatchStatus status = MatchStatus.SCHEDULED;

    @Column(name = "scheduled_time")
    private LocalDateTime scheduledTime;

    @OneToOne(mappedBy = "match", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private MatchResultEntity result;

    public PlayerEntity getPlayer1() { return player1; }
    public void setPlayer1(PlayerEntity player1) { this.player1 = player1; }
    public PlayerEntity getPlayer2() { return player2; }
    public void setPlayer2(PlayerEntity player2) { this.player2 = player2; }
    public TrackEntity getTrack() { return track; }
    public void setTrack(TrackEntity track) { this.track = track; }
    public MatchFormat getFormat() { return format; }
    public void setFormat(MatchFormat format) { this.format = format; }
    public MatchStatus getStatus() { return status; }
    public void setStatus(MatchStatus status) { this.status = status; }
    public LocalDateTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; }
    public MatchResultEntity getResult() { return result; }
    public void setResult(MatchResultEntity result) { this.result = result; }
}
