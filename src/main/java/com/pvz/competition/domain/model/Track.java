package com.pvz.competition.domain.model;

import com.pvz.competition.domain.model.enums.RegistrationStatus;
import com.pvz.competition.domain.model.enums.TrackStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 赛道 — 属于场地，接受选手报名
 */
public class Track {
    private String id;
    private String name;
    private int capacity;
    private TrackStatus status;
    private Venue venue;
    private final List<PlayerRegistration> registrations = new ArrayList<>();

    public Track(String id, String name, int capacity, Venue venue) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.status = TrackStatus.ACTIVE;
        this.venue = venue;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public TrackStatus getStatus() { return status; }
    public void setStatus(TrackStatus status) { this.status = status; }
    public Venue getVenue() { return venue; }
    public void setVenue(Venue venue) { this.venue = venue; }
    public List<PlayerRegistration> getRegistrations() { return registrations; }

    /**
     * 选手报名此赛道
     */
    public PlayerRegistration registerPlayer(Player player) {
        if (status != TrackStatus.ACTIVE) {
            throw new IllegalStateException("赛道 " + name + " 当前不可报名，状态: " + status);
        }
        long confirmed = registrations.stream()
                .filter(r -> r.getStatus() != RegistrationStatus.CANCELLED)
                .count();
        if (confirmed >= capacity) {
            throw new IllegalStateException("赛道 " + name + " 已满（容量: " + capacity + "）");
        }
        PlayerRegistration registration = new PlayerRegistration(player, this);
        registrations.add(registration);
        player.addRegistration(registration);
        return registration;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Track track = (Track) o;
        return Objects.equals(id, track.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + " [" + status + "] (容量:" + capacity + ")";
    }
}
