package com.pvz.competition.infrastructure.persistence.mapper;

import com.pvz.competition.domain.Competition;
import com.pvz.competition.domain.stage.CompetitionStage;
import com.pvz.competition.infrastructure.persistence.entity.CompetitionEntity;
import com.pvz.competition.infrastructure.persistence.entity.CompetitionStageEntity;
import com.pvz.competition.infrastructure.persistence.entity.PlayerEntity;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class CompetitionMapper {

    private final PlayerMapper playerMapper;

    public CompetitionMapper(PlayerMapper playerMapper) {
        this.playerMapper = playerMapper;
    }

    /**
     * 将实体转为领域对象（不含 stages 和 players 的完整加载，由 Service 按需填充）
     */
    public Competition toDomain(CompetitionEntity entity) {
        if (entity == null) return null;
        Competition comp = new Competition(
                entity.getId().toString(),
                entity.getName()
        );
        comp.setStatus(entity.getStatus());

        if (entity.getRegisteredPlayers() != null) {
            for (PlayerEntity pe : entity.getRegisteredPlayers()) {
                comp.getRegisteredPlayers().add(playerMapper.toDomain(pe));
            }
        }
        return comp;
    }

    public CompetitionEntity toEntity(Competition domain) {
        if (domain == null) return null;
        CompetitionEntity entity = new CompetitionEntity();
        if (domain.getId() != null) {
            entity.setId(UUID.fromString(domain.getId()));
        }
        entity.setName(domain.getName());
        entity.setStatus(domain.getStatus());
        return entity;
    }

    public void updateEntity(CompetitionEntity entity, Competition domain) {
        entity.setName(domain.getName());
        entity.setStatus(domain.getStatus());
    }
}
