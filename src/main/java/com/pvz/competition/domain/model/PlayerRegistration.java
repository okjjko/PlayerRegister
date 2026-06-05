package com.pvz.competition.domain.model;

import com.pvz.competition.domain.model.enums.RegistrationStatus;

import java.util.Objects;

/**
 * 报名记录 — 关联 Player 和 Track
 */
public class PlayerRegistration {
    private String id;
    private final Player player;
    private final Track track;
    private RegistrationStatus status;
    private int seedRank;

    public PlayerRegistration(Player player, Track track) {
        this.player = player;
        this.track = track;
        this.status = RegistrationStatus.PENDING;
        this.seedRank = 0;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Player getPlayer() { return player; }
    public Track getTrack() { return track; }
    public RegistrationStatus getStatus() { return status; }
    public void setStatus(RegistrationStatus status) { this.status = status; }
    public int getSeedRank() { return seedRank; }
    public void setSeedRank(int seedRank) { this.seedRank = seedRank; }

    public void confirm() {
        if (status != RegistrationStatus.PENDING) {
            throw new IllegalStateException("报名记录 " + id + " 状态为 " + status + "，无法确认");
        }
        status = RegistrationStatus.CONFIRMED;
    }

    public void cancel() {
        if (status == RegistrationStatus.CANCELLED) {
            throw new IllegalStateException("报名记录 " + id + " 已取消");
        }
        status = RegistrationStatus.CANCELLED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlayerRegistration that = (PlayerRegistration) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return player + " -> " + track + " [" + status + "]";
    }
}
