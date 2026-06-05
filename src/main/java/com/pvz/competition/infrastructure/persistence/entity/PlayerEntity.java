package com.pvz.competition.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "players")
public class PlayerEntity extends BaseEntity {

    @Column(nullable = false)
    private String name;

    private String team;

    private String contact;

    @OneToMany(mappedBy = "player")
    private List<PlayerRegistrationEntity> registrations = new ArrayList<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTeam() { return team; }
    public void setTeam(String team) { this.team = team; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public List<PlayerRegistrationEntity> getRegistrations() { return registrations; }
    public void setRegistrations(List<PlayerRegistrationEntity> registrations) { this.registrations = registrations; }
}
