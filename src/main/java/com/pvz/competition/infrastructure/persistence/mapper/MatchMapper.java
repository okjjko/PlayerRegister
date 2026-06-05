package com.pvz.competition.infrastructure.persistence.mapper;

import com.pvz.competition.domain.model.Match;
import com.pvz.competition.domain.model.MatchResult;
import com.pvz.competition.domain.model.Score;
import com.pvz.competition.infrastructure.persistence.entity.*;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MatchMapper {

    private final PlayerMapper playerMapper;
    private final VenueMapper venueMapper;

    public MatchMapper(PlayerMapper playerMapper, VenueMapper venueMapper) {
        this.playerMapper = playerMapper;
        this.venueMapper = venueMapper;
    }

    public Match toDomain(MatchEntity entity) {
        if (entity == null) return null;
        Match match = new Match(
                playerMapper.toDomain(entity.getPlayer1()),
                playerMapper.toDomain(entity.getPlayer2())
        );
        match.setId(entity.getId().toString());
        match.setFormat(entity.getFormat());
        match.setStatus(entity.getStatus());
        match.setScheduledTime(entity.getScheduledTime());
        if (entity.getTrack() != null) {
            match.setTrack(venueMapper.toTrackDomain(entity.getTrack(), null));
        }
        if (entity.getResult() != null) {
            MatchResult result = toResultDomain(entity.getResult(), match);
            match.setResult(result);
        }
        return match;
    }

    public MatchResult toResultDomain(MatchResultEntity entity, Match match) {
        if (entity == null) return null;
        MatchResult result = new MatchResult(match);
        result.setId(entity.getId().toString());
        // winner/loser set by recordResult but here we just set directly for loaded state
        result.setDetails(entity.getDetails());
        return result;
    }

    public MatchEntity toEntity(Match domain) {
        if (domain == null) return null;
        MatchEntity entity = new MatchEntity();
        if (domain.getId() != null) {
            entity.setId(UUID.fromString(domain.getId()));
        }
        if (domain.getPlayer1() != null) {
            entity.setPlayer1(new PlayerEntity());
            entity.getPlayer1().setId(UUID.fromString(domain.getPlayer1().getId()));
        }
        if (domain.getPlayer2() != null) {
            entity.setPlayer2(new PlayerEntity());
            entity.getPlayer2().setId(UUID.fromString(domain.getPlayer2().getId()));
        }
        entity.setFormat(domain.getFormat());
        entity.setStatus(domain.getStatus());
        entity.setScheduledTime(domain.getScheduledTime());
        return entity;
    }
}
