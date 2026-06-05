package com.pvz.competition.infrastructure.persistence.repository;

import com.pvz.competition.infrastructure.persistence.entity.MatchResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MatchResultRepository extends JpaRepository<MatchResultEntity, UUID> {
}
