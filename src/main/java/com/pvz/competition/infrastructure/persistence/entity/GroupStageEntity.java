package com.pvz.competition.infrastructure.persistence.entity;

import com.pvz.competition.domain.model.enums.GroupAssignmentStrategy;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "group_stages")
@DiscriminatorValue("GROUP")
public class GroupStageEntity extends CompetitionStageEntity {

    @Column(name = "players_per_group")
    private Integer playersPerGroup;

    @Column(name = "tracks_per_group")
    private Integer tracksPerGroup;

    @Enumerated(EnumType.STRING)
    @Column(name = "assignment_strategy", length = 20)
    private GroupAssignmentStrategy assignmentStrategy = GroupAssignmentStrategy.RANDOM;

    @OneToMany(mappedBy = "groupStage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GroupEntity> groups = new ArrayList<>();

    public Integer getPlayersPerGroup() { return playersPerGroup; }
    public void setPlayersPerGroup(Integer playersPerGroup) { this.playersPerGroup = playersPerGroup; }
    public Integer getTracksPerGroup() { return tracksPerGroup; }
    public void setTracksPerGroup(Integer tracksPerGroup) { this.tracksPerGroup = tracksPerGroup; }
    public GroupAssignmentStrategy getAssignmentStrategy() { return assignmentStrategy; }
    public void setAssignmentStrategy(GroupAssignmentStrategy assignmentStrategy) { this.assignmentStrategy = assignmentStrategy; }
    public List<GroupEntity> getGroups() { return groups; }
    public void setGroups(List<GroupEntity> groups) { this.groups = groups; }
}
