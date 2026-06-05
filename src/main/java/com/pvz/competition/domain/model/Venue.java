package com.pvz.competition.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 场地 — 聚合根，包含多条赛道
 */
public class Venue {
    private String id;
    private String name;
    private String location;
    private final List<Track> tracks = new ArrayList<>();

    public Venue(String id, String name, String location) {
        this.id = id;
        this.name = name;
        this.location = location;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public List<Track> getTracks() {
        return Collections.unmodifiableList(tracks);
    }

    /**
     * 添加赛道到场地（组合关系）
     */
    public Track addTrack(String trackId, String trackName, int capacity) {
        Track track = new Track(trackId, trackName, capacity, this);
        tracks.add(track);
        return track;
    }

    /**
     * 直接添加已构建的赛道对象
     */
    public void addTrack(Track track) {
        tracks.add(track);
    }

    public void removeTrack(Track track) {
        tracks.remove(track);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Venue venue = (Venue) o;
        return Objects.equals(id, venue.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + " @ " + location;
    }
}
