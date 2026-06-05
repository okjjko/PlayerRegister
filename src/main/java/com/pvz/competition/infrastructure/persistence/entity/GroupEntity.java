package com.pvz.competition.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "groups")
public class GroupEntity extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_stage_id", nullable = false)
    private GroupStageEntity groupStage;

    @ManyToMany
    @JoinTable(
            name = "group_players",
            joinColumns = @JoinColumn(name = "group_id"),
            inverseJoinColumns = @JoinColumn(name = "player_id")
    )
    private List<PlayerEntity> players = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "group_tracks",
            joinColumns = @JoinColumn(name = "group_id"),
            inverseJoinColumns = @JoinColumn(name = "track_id")
    )
    private List<TrackEntity> tracks = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "group_matches",
            joinColumns = @JoinColumn(name = "group_id"),
            inverseJoinColumns = @JoinColumn(name = "match_id")
    )
    private List<MatchEntity> matches = new ArrayList<>();

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GroupStandingEntity> standings = new ArrayList<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public GroupStageEntity getGroupStage() { return groupStage; }
    public void setGroupStage(GroupStageEntity groupStage) { this.groupStage = groupStage; }
    public List<PlayerEntity> getPlayers() { return players; }
    public void setPlayers(List<PlayerEntity> players) { this.players = players; }
    public List<TrackEntity> getTracks() { return tracks; }
    public void setTracks(List<TrackEntity> tracks) { this.tracks = tracks; }
    public List<MatchEntity> getMatches() { return matches; }
    public void setMatches(List<MatchEntity> matches) { this.matches = matches; }
    public List<GroupStandingEntity> getStandings() { return standings; }
    public void setStandings(List<GroupStandingEntity> standings) { this.standings = standings; }
}
