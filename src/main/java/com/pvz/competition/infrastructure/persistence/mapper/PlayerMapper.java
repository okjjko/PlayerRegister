package com.pvz.competition.infrastructure.persistence.mapper;

import com.pvz.competition.domain.model.Player;
import com.pvz.competition.infrastructure.persistence.entity.PlayerEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class PlayerMapper {

    public Player toDomain(PlayerEntity entity) {
        if (entity == null) return null;
        Player player = new Player(
                entity.getId().toString(),
                entity.getName(),
                entity.getTeam(),
                entity.getContact()
        );
        return player;
    }

    public PlayerEntity toEntity(Player domain) {
        if (domain == null) return null;
        PlayerEntity entity = new PlayerEntity();
        if (domain.getId() != null) {
            entity.setId(UUID.fromString(domain.getId()));
        }
        entity.setName(domain.getName());
        entity.setTeam(domain.getTeam());
        entity.setContact(domain.getContact());
        return entity;
    }

    public void updateEntity(PlayerEntity entity, Player domain) {
        entity.setName(domain.getName());
        entity.setTeam(domain.getTeam());
        entity.setContact(domain.getContact());
    }

    public List<Player> toDomainList(List<PlayerEntity> entities) {
        return entities.stream().map(this::toDomain).toList();
    }

    public List<PlayerEntity> toEntityList(List<Player> domains) {
        return domains.stream().map(this::toEntity).toList();
    }
}
