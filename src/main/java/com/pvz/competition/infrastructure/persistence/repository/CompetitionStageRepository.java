package com.pvz.competition.infrastructure.persistence.repository;

import com.pvz.competition.infrastructure.persistence.entity.CompetitionStageEntity;
import com.pvz.competition.infrastructure.persistence.entity.CompetitionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CompetitionStageRepository extends JpaRepository<CompetitionStageEntity, UUID> {
    List<CompetitionStageEntity> findByCompetitionOrderByStageOrderAsc(CompetitionEntity competition);
}
