package com.pvz.competition.application.service;

import com.pvz.competition.application.dto.request.RecordMatchResultRequest;
import com.pvz.competition.application.dto.response.MatchResponse;
import com.pvz.competition.application.dto.response.PlayerResponse;
import com.pvz.competition.domain.model.Match;
import com.pvz.competition.domain.model.Player;
import com.pvz.competition.infrastructure.persistence.entity.MatchEntity;
import com.pvz.competition.infrastructure.persistence.entity.MatchResultEntity;
import com.pvz.competition.infrastructure.persistence.entity.PlayerEntity;
import com.pvz.competition.infrastructure.persistence.mapper.MatchMapper;
import com.pvz.competition.infrastructure.persistence.repository.MatchRepository;
import com.pvz.competition.infrastructure.persistence.repository.MatchResultRepository;
import com.pvz.competition.infrastructure.persistence.repository.PlayerRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class MatchService {

    private final MatchRepository matchRepository;
    private final MatchResultRepository matchResultRepository;
    private final PlayerRepository playerRepository;
    private final MatchMapper matchMapper;

    public MatchService(MatchRepository matchRepository,
                        MatchResultRepository matchResultRepository,
                        PlayerRepository playerRepository,
                        MatchMapper matchMapper) {
        this.matchRepository = matchRepository;
        this.matchResultRepository = matchResultRepository;
        this.playerRepository = playerRepository;
        this.matchMapper = matchMapper;
    }

    @Transactional(readOnly = true)
    public MatchResponse getMatch(UUID id) {
        return toResponse(findOrThrow(id));
    }

    public MatchResponse startMatch(UUID id) {
        MatchEntity entity = findOrThrow(id);
        entity.setStatus(com.pvz.competition.domain.model.enums.MatchStatus.IN_PROGRESS);
        entity = matchRepository.save(entity);
        return toResponse(entity);
    }

    public MatchResponse recordResult(UUID id, RecordMatchResultRequest request) {
        MatchEntity entity = findOrThrow(id);
        PlayerEntity winner = playerRepository.findById(request.winnerId())
                .orElseThrow(() -> new EntityNotFoundException("选手不存在: " + request.winnerId()));

        PlayerEntity loser;
        if (entity.getPlayer1().getId().equals(winner.getId())) {
            loser = entity.getPlayer2();
        } else {
            loser = entity.getPlayer1();
        }

        MatchResultEntity result = new MatchResultEntity();
        result.setMatch(entity);
        result.setWinner(winner);
        result.setLoser(loser);
        matchResultRepository.save(result);

        entity.setStatus(com.pvz.competition.domain.model.enums.MatchStatus.COMPLETED);
        entity = matchRepository.save(entity);
        return toResponse(entity);
    }

    private MatchEntity findOrThrow(UUID id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("比赛不存在: " + id));
    }

    private MatchResponse toResponse(MatchEntity entity) {
        PlayerResponse p1 = entity.getPlayer1() != null
                ? new PlayerResponse(entity.getPlayer1().getId(), entity.getPlayer1().getName(),
                entity.getPlayer1().getTeam(), entity.getPlayer1().getContact()) : null;
        PlayerResponse p2 = entity.getPlayer2() != null
                ? new PlayerResponse(entity.getPlayer2().getId(), entity.getPlayer2().getName(),
                entity.getPlayer2().getTeam(), entity.getPlayer2().getContact()) : null;
        PlayerResponse winner = null;
        if (entity.getResult() != null && entity.getResult().getWinner() != null) {
            winner = new PlayerResponse(entity.getResult().getWinner().getId(),
                    entity.getResult().getWinner().getName(),
                    entity.getResult().getWinner().getTeam(),
                    entity.getResult().getWinner().getContact());
        }
        return new MatchResponse(entity.getId(), p1, p2,
                entity.getFormat().name(), entity.getStatus().name(),
                entity.getScheduledTime(), winner);
    }
}
