package com.pvz.competition.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "venues")
public class VenueEntity extends BaseEntity {

    @Column(nullable = false)
    private String name;

    private String location;

    @OneToMany(mappedBy = "venue", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TrackEntity> tracks = new ArrayList<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public List<TrackEntity> getTracks() { return tracks; }
    public void setTracks(List<TrackEntity> tracks) { this.tracks = tracks; }
}
