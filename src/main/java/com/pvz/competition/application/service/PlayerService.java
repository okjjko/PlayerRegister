package com.pvz.competition.application.service;

import com.pvz.competition.application.dto.request.CreatePlayerRequest;
import com.pvz.competition.application.dto.request.UpdatePlayerRequest;
import com.pvz.competition.application.dto.response.PlayerResponse;
import com.pvz.competition.infrastructure.persistence.entity.PlayerEntity;
import com.pvz.competition.infrastructure.persistence.repository.PlayerRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public PlayerResponse createPlayer(CreatePlayerRequest request) {
        PlayerEntity entity = new PlayerEntity();
        entity.setName(request.name());
        entity.setTeam(request.team());
        entity.setContact(request.contact());
        entity = playerRepository.save(entity);
        return toResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<PlayerResponse> listPlayers() {
        return playerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PlayerResponse getPlayer(UUID id) {
        return toResponse(findOrThrow(id));
    }

    public PlayerResponse updatePlayer(UUID id, UpdatePlayerRequest request) {
        PlayerEntity entity = findOrThrow(id);
        entity.setName(request.name());
        entity.setTeam(request.team());
        entity.setContact(request.contact());
        entity = playerRepository.save(entity);
        return toResponse(entity);
    }

    public void deletePlayer(UUID id) {
        playerRepository.deleteById(id);
    }

    PlayerEntity findOrThrow(UUID id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("选手不存在: " + id));
    }

    private PlayerResponse toResponse(PlayerEntity entity) {
        return new PlayerResponse(entity.getId(), entity.getName(), entity.getTeam(), entity.getContact());
    }
}
