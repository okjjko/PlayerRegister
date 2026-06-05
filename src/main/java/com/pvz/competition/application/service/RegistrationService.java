package com.pvz.competition.application.service;

import com.pvz.competition.application.dto.request.RegisterPlayerRequest;
import com.pvz.competition.application.dto.response.RegistrationResponse;
import com.pvz.competition.application.dto.response.TrackResponse;
import com.pvz.competition.domain.model.Player;
import com.pvz.competition.domain.model.PlayerRegistration;
import com.pvz.competition.domain.model.Track;
import com.pvz.competition.domain.model.Venue;
import com.pvz.competition.infrastructure.persistence.entity.*;
import com.pvz.competition.infrastructure.persistence.repository.PlayerRegistrationRepository;
import com.pvz.competition.infrastructure.persistence.repository.PlayerRepository;
import com.pvz.competition.infrastructure.persistence.repository.TrackRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class RegistrationService {

    private final PlayerRegistrationRepository registrationRepository;
    private final PlayerRepository playerRepository;
    private final TrackRepository trackRepository;
    private final PlayerService playerService;

    public RegistrationService(PlayerRegistrationRepository registrationRepository,
                                PlayerRepository playerRepository,
                                TrackRepository trackRepository,
                                PlayerService playerService) {
        this.registrationRepository = registrationRepository;
        this.playerRepository = playerRepository;
        this.trackRepository = trackRepository;
        this.playerService = playerService;
    }

    public RegistrationResponse registerPlayerToTrack(UUID trackId, RegisterPlayerRequest request) {
        TrackEntity track = trackRepository.findById(trackId)
                .orElseThrow(() -> new EntityNotFoundException("赛道不存在: " + trackId));
        PlayerEntity player = playerService.findOrThrow(request.playerId());

        PlayerRegistrationEntity registration = new PlayerRegistrationEntity();
        registration.setPlayer(player);
        registration.setTrack(track);
        registration = registrationRepository.save(registration);
        return toResponse(registration);
    }

    public RegistrationResponse confirmRegistration(UUID id) {
        PlayerRegistrationEntity reg = findOrThrow(id);
        reg.setStatus(com.pvz.competition.domain.model.enums.RegistrationStatus.CONFIRMED);
        reg = registrationRepository.save(reg);
        return toResponse(reg);
    }

    public RegistrationResponse cancelRegistration(UUID id) {
        PlayerRegistrationEntity reg = findOrThrow(id);
        reg.setStatus(com.pvz.competition.domain.model.enums.RegistrationStatus.CANCELLED);
        reg = registrationRepository.save(reg);
        return toResponse(reg);
    }

    @Transactional(readOnly = true)
    public List<RegistrationResponse> listByTrack(UUID trackId) {
        return registrationRepository.findByTrackId(trackId).stream()
                .map(this::toResponse).toList();
    }

    private PlayerRegistrationEntity findOrThrow(UUID id) {
        return registrationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("报名记录不存在: " + id));
    }

    private RegistrationResponse toResponse(PlayerRegistrationEntity entity) {
        var playerRes = new com.pvz.competition.application.dto.response.PlayerResponse(
                entity.getPlayer().getId(), entity.getPlayer().getName(),
                entity.getPlayer().getTeam(), entity.getPlayer().getContact());
        var trackRes = new TrackResponse(
                entity.getTrack().getId(), entity.getTrack().getName(),
                entity.getTrack().getCapacity(), entity.getTrack().getStatus().name());
        return new RegistrationResponse(entity.getId(), playerRes, trackRes,
                entity.getStatus().name(), entity.getSeedRank());
    }
}
