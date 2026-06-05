package com.pvz.competition.application.service;

import com.pvz.competition.application.dto.request.AddTrackRequest;
import com.pvz.competition.application.dto.request.CreateVenueRequest;
import com.pvz.competition.application.dto.request.UpdateVenueRequest;
import com.pvz.competition.application.dto.response.TrackResponse;
import com.pvz.competition.application.dto.response.VenueResponse;
import com.pvz.competition.domain.model.Venue;
import com.pvz.competition.infrastructure.persistence.entity.TrackEntity;
import com.pvz.competition.infrastructure.persistence.entity.VenueEntity;
import com.pvz.competition.infrastructure.persistence.mapper.VenueMapper;
import com.pvz.competition.infrastructure.persistence.repository.VenueRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class VenueService {

    private final VenueRepository venueRepository;
    private final VenueMapper venueMapper;

    public VenueService(VenueRepository venueRepository, VenueMapper venueMapper) {
        this.venueRepository = venueRepository;
        this.venueMapper = venueMapper;
    }

    public VenueResponse createVenue(CreateVenueRequest request) {
        VenueEntity entity = new VenueEntity();
        entity.setName(request.name());
        entity.setLocation(request.location());
        entity = venueRepository.save(entity);
        return toResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<VenueResponse> listVenues() {
        return venueRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public VenueResponse getVenue(UUID id) {
        VenueEntity entity = findOrThrow(id);
        return toResponse(entity);
    }

    public VenueResponse updateVenue(UUID id, UpdateVenueRequest request) {
        VenueEntity entity = findOrThrow(id);
        entity.setName(request.name());
        entity.setLocation(request.location());
        entity = venueRepository.save(entity);
        return toResponse(entity);
    }

    public TrackResponse addTrack(UUID venueId, AddTrackRequest request) {
        VenueEntity venue = findOrThrow(venueId);
        TrackEntity track = new TrackEntity();
        track.setName(request.name());
        track.setCapacity(request.capacity());
        track.setVenue(venue);
        venue.getTracks().add(track);
        venueRepository.save(venue);
        return new TrackResponse(track.getId(), track.getName(), track.getCapacity(), track.getStatus().name());
    }

    private VenueEntity findOrThrow(UUID id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("场地不存在: " + id));
    }

    private VenueResponse toResponse(VenueEntity entity) {
        List<TrackResponse> tracks = entity.getTracks().stream()
                .map(t -> new TrackResponse(t.getId(), t.getName(), t.getCapacity(), t.getStatus().name()))
                .toList();
        return new VenueResponse(entity.getId(), entity.getName(), entity.getLocation(), tracks);
    }
}
