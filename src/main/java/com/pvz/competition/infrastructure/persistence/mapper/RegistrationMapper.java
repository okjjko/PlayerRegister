package com.pvz.competition.infrastructure.persistence.mapper;

import com.pvz.competition.domain.model.PlayerRegistration;
import com.pvz.competition.infrastructure.persistence.entity.*;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class RegistrationMapper {

    public PlayerRegistration toDomain(PlayerRegistrationEntity entity) {
        if (entity == null) return null;
        PlayerRegistration reg = new PlayerRegistration(
                null, // player and track set by service from loaded entities
                null
        );
        reg.setId(entity.getId().toString());
        reg.setStatus(entity.getStatus());
        reg.setSeedRank(entity.getSeedRank());
        return reg;
    }

    public PlayerRegistrationEntity toEntity(PlayerRegistration domain,
                                              PlayerEntity playerEntity,
                                              TrackEntity trackEntity) {
        if (domain == null) return null;
        PlayerRegistrationEntity entity = new PlayerRegistrationEntity();
        if (domain.getId() != null) {
            entity.setId(UUID.fromString(domain.getId()));
        }
        entity.setPlayer(playerEntity);
        entity.setTrack(trackEntity);
        entity.setStatus(domain.getStatus());
        entity.setSeedRank(domain.getSeedRank());
        return entity;
    }
}
