package com.pvz.competition.infrastructure.persistence.repository;

import com.pvz.competition.domain.model.enums.CompetitionStatus;
import com.pvz.competition.infrastructure.persistence.entity.CompetitionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CompetitionRepository extends JpaRepository<CompetitionEntity, UUID> {
    List<CompetitionEntity> findByStatus(CompetitionStatus status);
}
