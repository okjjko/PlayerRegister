package com.pvz.competition.infrastructure.persistence.repository;

import com.pvz.competition.infrastructure.persistence.entity.TrackEntity;
import com.pvz.competition.infrastructure.persistence.entity.VenueEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TrackRepository extends JpaRepository<TrackEntity, UUID> {
    List<TrackEntity> findByVenue(VenueEntity venue);
    List<TrackEntity> findByVenueId(UUID venueId);
}
