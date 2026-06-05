package com.pvz.competition.infrastructure.persistence.entity;

import com.pvz.competition.domain.model.enums.TrackStatus;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tracks")
public class TrackEntity extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int capacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrackStatus status = TrackStatus.ACTIVE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venue_id", nullable = false)
    private VenueEntity venue;

    @OneToMany(mappedBy = "track", cascade = CascadeType.ALL)
    private List<PlayerRegistrationEntity> registrations = new ArrayList<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public TrackStatus getStatus() { return status; }
    public void setStatus(TrackStatus status) { this.status = status; }
    public VenueEntity getVenue() { return venue; }
    public void setVenue(VenueEntity venue) { this.venue = venue; }
    public List<PlayerRegistrationEntity> getRegistrations() { return registrations; }
    public void setRegistrations(List<PlayerRegistrationEntity> registrations) { this.registrations = registrations; }
}
