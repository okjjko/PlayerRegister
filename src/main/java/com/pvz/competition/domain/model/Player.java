package com.pvz.competition.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 选手实体
 */
public class Player {
    private String id;
    private String name;
    private String team;
    private String contact;
    private final List<PlayerRegistration> registrations = new ArrayList<>();

    public Player(String id, String name, String team, String contact) {
        this.id = id;
        this.name = name;
        this.team = team;
        this.contact = contact;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTeam() { return team; }
    public void setTeam(String team) { this.team = team; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public List<PlayerRegistration> getRegistrations() { return registrations; }

    public void addRegistration(PlayerRegistration registration) {
        registrations.add(registration);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return Objects.equals(id, player.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + (team != null ? "(" + team + ")" : "");
    }
}
