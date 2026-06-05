package com.pvz.competition.infrastructure.persistence.mapper;

import com.pvz.competition.domain.model.Track;
import com.pvz.competition.domain.model.Venue;
import com.pvz.competition.infrastructure.persistence.entity.TrackEntity;
import com.pvz.competition.infrastructure.persistence.entity.VenueEntity;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class VenueMapper {

    private final PlayerMapper playerMapper;

    public VenueMapper(PlayerMapper playerMapper) {
        this.playerMapper = playerMapper;
    }

    public Venue toDomain(VenueEntity entity) {
        if (entity == null) return null;
        Venue venue = new Venue(
                entity.getId().toString(),
                entity.getName(),
                entity.getLocation()
        );
        for (TrackEntity trackEntity : entity.getTracks()) {
            Track track = toTrackDomain(trackEntity, venue);
            venue.addTrack(track);
        }
        return venue;
    }

    public VenueEntity toEntity(Venue domain) {
        if (domain == null) return null;
        VenueEntity entity = new VenueEntity();
        if (domain.getId() != null) {
            entity.setId(UUID.fromString(domain.getId()));
        }
        entity.setName(domain.getName());
        entity.setLocation(domain.getLocation());
        return entity;
    }

    public void updateEntity(VenueEntity entity, Venue domain) {
        entity.setName(domain.getName());
        entity.setLocation(domain.getLocation());
    }

    public Track toTrackDomain(TrackEntity entity, Venue venue) {
        if (entity == null) return null;
        Track track = new Track(
                entity.getId().toString(),
                entity.getName(),
                entity.getCapacity(),
                venue
        );
        track.setStatus(entity.getStatus());
        return track;
    }

    public TrackEntity toTrackEntity(Track domain, VenueEntity venueEntity) {
        if (domain == null) return null;
        TrackEntity entity = new TrackEntity();
        if (domain.getId() != null) {
            entity.setId(UUID.fromString(domain.getId()));
        }
        entity.setName(domain.getName());
        entity.setCapacity(domain.getCapacity());
        entity.setStatus(domain.getStatus());
        entity.setVenue(venueEntity);
        return entity;
    }
}
