package com.pvz.competition.infrastructure.persistence.repository;

import com.pvz.competition.domain.model.enums.RegistrationStatus;
import com.pvz.competition.infrastructure.persistence.entity.PlayerRegistrationEntity;
import com.pvz.competition.infrastructure.persistence.entity.TrackEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PlayerRegistrationRepository extends JpaRepository<PlayerRegistrationEntity, UUID> {
    List<PlayerRegistrationEntity> findByTrack(TrackEntity track);
    List<PlayerRegistrationEntity> findByTrackId(UUID trackId);
    long countByTrackIdAndStatusNot(UUID trackId, RegistrationStatus status);
}
