package com.pvz.competition.infrastructure.persistence.entity;

import com.pvz.competition.domain.model.enums.CompetitionStatus;
import com.pvz.competition.domain.model.enums.CompetitionVisibility;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "competitions")
public class CompetitionEntity extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CompetitionStatus status = CompetitionStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CompetitionVisibility visibility = CompetitionVisibility.PRIVATE;

    @Column(name = "creator_id")
    private UUID creatorId;

    @OneToMany(mappedBy = "competition", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("stageOrder ASC")
    private List<CompetitionStageEntity> stages = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "competition_players",
            joinColumns = @JoinColumn(name = "competition_id"),
            inverseJoinColumns = @JoinColumn(name = "player_id")
    )
    private Set<PlayerEntity> registeredPlayers = new HashSet<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public CompetitionStatus getStatus() { return status; }
    public void setStatus(CompetitionStatus status) { this.status = status; }
    public CompetitionVisibility getVisibility() { return visibility; }
    public void setVisibility(CompetitionVisibility visibility) { this.visibility = visibility; }
    public UUID getCreatorId() { return creatorId; }
    public void setCreatorId(UUID creatorId) { this.creatorId = creatorId; }
    public List<CompetitionStageEntity> getStages() { return stages; }
    public void setStages(List<CompetitionStageEntity> stages) { this.stages = stages; }
    public Set<PlayerEntity> getRegisteredPlayers() { return registeredPlayers; }
    public void setRegisteredPlayers(Set<PlayerEntity> registeredPlayers) { this.registeredPlayers = registeredPlayers; }
}
