package com.pvz.competition.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pvz.competition.application.dto.request.CreateCompetitionRequest;
import com.pvz.competition.application.dto.request.CreateStageRequest;
import com.pvz.competition.application.dto.request.RegisterPlayerRequest;
import com.pvz.competition.application.dto.response.*;
import com.pvz.competition.domain.Competition;
import com.pvz.competition.domain.model.Player;
import com.pvz.competition.domain.model.enums.CompetitionVisibility;
import com.pvz.competition.domain.model.enums.GroupAssignmentStrategy;
import com.pvz.competition.domain.model.enums.MatchFormat;
import com.pvz.competition.domain.rule.TopNRule;
import com.pvz.competition.domain.stage.*;
import com.pvz.competition.infrastructure.persistence.entity.*;
import com.pvz.competition.infrastructure.persistence.mapper.CompetitionMapper;
import com.pvz.competition.infrastructure.persistence.mapper.StageMapper;
import com.pvz.competition.infrastructure.persistence.repository.CompetitionRepository;
import com.pvz.competition.infrastructure.persistence.repository.CompetitionStageRepository;
import com.pvz.competition.infrastructure.persistence.repository.PlayerRepository;
import com.pvz.competition.interfaces.rest.auth.AuthContext;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CompetitionService {

    private final CompetitionRepository competitionRepository;
    private final CompetitionStageRepository stageRepository;
    private final PlayerRepository playerRepository;
    private final CompetitionMapper competitionMapper;
    private final StageMapper stageMapper;
    private final PlayerService playerService;
    private final ObjectMapper objectMapper;

    public CompetitionService(CompetitionRepository competitionRepository,
                               CompetitionStageRepository stageRepository,
                               PlayerRepository playerRepository,
                               CompetitionMapper competitionMapper,
                               StageMapper stageMapper,
                               PlayerService playerService,
                               ObjectMapper objectMapper) {
        this.competitionRepository = competitionRepository;
        this.stageRepository = stageRepository;
        this.playerRepository = playerRepository;
        this.competitionMapper = competitionMapper;
        this.stageMapper = stageMapper;
        this.playerService = playerService;
        this.objectMapper = objectMapper;
    }

    public CompetitionResponse createCompetition(CreateCompetitionRequest request) {
        CompetitionEntity entity = new CompetitionEntity();
        entity.setName(request.name());
        // 设置创建者为当前用户
        if (AuthContext.isAuthenticated()) {
            entity.setCreatorId(AuthContext.get().id());
        }
        entity = competitionRepository.save(entity);
        return toResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<CompetitionResponse> listCompetitions() {
        UserResponse currentUser = AuthContext.get();
        return competitionRepository.findAll().stream()
                .filter(e -> isVisibleTo(e, currentUser))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CompetitionResponse getCompetition(UUID id) {
        CompetitionEntity entity = findOrThrow(id);
        UserResponse currentUser = AuthContext.get();
        if (!isVisibleTo(entity, currentUser)) {
            throw new EntityNotFoundException("赛事不存在: " + id);
        }
        return toResponse(entity);
    }

    /**
     * 公布赛事（仅创建者或管理员）
     */
    public CompetitionResponse publishCompetition(UUID id) {
        CompetitionEntity comp = findOrThrow(id);
        checkOwnership(comp);
        comp.setVisibility(CompetitionVisibility.PUBLIC);
        comp = competitionRepository.save(comp);
        return toResponse(comp);
    }

    public StageSummaryResponse addStage(UUID competitionId, CreateStageRequest request) {
        CompetitionEntity comp = findOrThrow(competitionId);
        checkOwnership(comp);

        CompetitionStageEntity stageEntity = switch (request.stageType().toUpperCase()) {
            case "GROUP" -> {
                GroupStageEntity e = new GroupStageEntity();
                e.setPlayersPerGroup(request.playersPerGroup());
                e.setTracksPerGroup(request.tracksPerGroup());
                e.setAssignmentStrategy(request.assignmentStrategy() != null
                        ? GroupAssignmentStrategy.valueOf(request.assignmentStrategy())
                        : GroupAssignmentStrategy.RANDOM);
                yield e;
            }
            case "KNOCKOUT" -> {
                KnockoutStageEntity e = new KnockoutStageEntity();
                e.setMatchFormat(request.matchFormat() != null
                        ? MatchFormat.valueOf(request.matchFormat())
                        : MatchFormat.BO1);
                yield e;
            }
            case "SWISS" -> {
                SwissStageEntity e = new SwissStageEntity();
                e.setTotalRounds(request.totalRounds() != null ? request.totalRounds() : 5);
                yield e;
            }
            case "ROUND_ROBIN" -> {
                RoundRobinStageEntity e = new RoundRobinStageEntity();
                e.setRounds(request.rounds() != null ? request.rounds() : 1);
                yield e;
            }
            default -> throw new IllegalArgumentException("未知的阶段类型: " + request.stageType());
        };

        stageEntity.setName(request.name());
        stageEntity.setStageOrder(request.order());
        stageEntity.setCompetition(comp);
        stageEntity.setAdvancementRuleType(request.advancementRuleType());
        stageEntity.setAdvancementRuleConfig(request.advancementRuleConfig());
        comp.getStages().add(stageEntity);
        competitionRepository.save(comp);

        return new StageSummaryResponse(stageEntity.getId(), stageEntity.getName(),
                stageEntity.getStageOrder(), stageEntity.getStatus().name(),
                request.stageType().toUpperCase());
    }

    public CompetitionResponse openRegistration(UUID competitionId) {
        CompetitionEntity comp = findOrThrow(competitionId);
        checkOwnership(comp);
        comp.setStatus(com.pvz.competition.domain.model.enums.CompetitionStatus.REGISTRATION);
        comp = competitionRepository.save(comp);
        return toResponse(comp);
    }

    public CompetitionResponse registerPlayer(UUID competitionId, RegisterPlayerRequest request) {
        CompetitionEntity comp = findOrThrow(competitionId);
        checkOwnership(comp);
        PlayerEntity player = playerService.findOrThrow(request.playerId());
        comp.getRegisteredPlayers().add(player);
        comp = competitionRepository.save(comp);
        return toResponse(comp);
    }

    public CompetitionResponse startCompetition(UUID competitionId) {
        CompetitionEntity comp = findOrThrow(competitionId);
        checkOwnership(comp);

        // 构建领域对象执行业务逻辑
        Competition domain = competitionMapper.toDomain(comp);

        // 重建阶段并设置晋级规则
        for (CompetitionStageEntity se : comp.getStages()) {
            CompetitionStage stage = stageMapper.toDomain(se);
            if (se.getAdvancementRuleType() != null) {
                stage.setAdvancementRule(stageMapper.deserializeRule(
                        se.getAdvancementRuleType(), se.getAdvancementRuleConfig()));
            }
            domain.addStage(stage);
        }

        domain.startCompetition();

        // 同步状态
        comp.setStatus(domain.getStatus());
        comp = competitionRepository.save(comp);
        return toResponse(comp);
    }

    public CompetitionResponse advanceToNextStage(UUID competitionId) {
        CompetitionEntity comp = findOrThrow(competitionId);
        checkOwnership(comp);
        Competition domain = competitionMapper.toDomain(comp);
        for (CompetitionStageEntity se : comp.getStages()) {
            CompetitionStage stage = stageMapper.toDomain(se);
            if (se.getAdvancementRuleType() != null) {
                stage.setAdvancementRule(stageMapper.deserializeRule(
                        se.getAdvancementRuleType(), se.getAdvancementRuleConfig()));
            }
            domain.addStage(stage);
        }

        domain.advanceToNextStage();
        comp.setStatus(domain.getStatus());
        comp = competitionRepository.save(comp);
        return toResponse(comp);
    }

    @Transactional(readOnly = true)
    public List<PlayerResponse> getRankings(UUID competitionId) {
        CompetitionEntity comp = findOrThrow(competitionId);
        Competition domain = competitionMapper.toDomain(comp);
        for (CompetitionStageEntity se : comp.getStages()) {
            domain.addStage(stageMapper.toDomain(se));
        }
        return domain.getFinalRankings().stream()
                .map(p -> new PlayerResponse(
                        UUID.fromString(p.getId()), p.getName(), p.getTeam(), p.getContact()))
                .toList();
    }

    private CompetitionEntity findOrThrow(UUID id) {
        return competitionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("赛事不存在: " + id));
    }

    private CompetitionResponse toResponse(CompetitionEntity entity) {
        List<StageSummaryResponse> stages = entity.getStages().stream()
                .map(s -> new StageSummaryResponse(s.getId(), s.getName(), s.getStageOrder(),
                        s.getStatus().name(), getStageType(s)))
                .toList();
        List<PlayerResponse> players = entity.getRegisteredPlayers().stream()
                .map(p -> new PlayerResponse(p.getId(), p.getName(), p.getTeam(), p.getContact()))
                .toList();
        return new CompetitionResponse(entity.getId(), entity.getName(),
                entity.getStatus().name(), entity.getVisibility().name(),
                entity.getCreatorId(), stages, players);
    }

    private String getStageType(CompetitionStageEntity e) {
        if (e instanceof GroupStageEntity) return "GROUP";
        if (e instanceof KnockoutStageEntity) return "KNOCKOUT";
        if (e instanceof SwissStageEntity) return "SWISS";
        if (e instanceof RoundRobinStageEntity) return "ROUND_ROBIN";
        return "UNKNOWN";
    }

    /**
     * 可见性判断：PUBLIC 对所有人可见；PRIVATE 仅创建者和管理员可见
     */
    private boolean isVisibleTo(CompetitionEntity entity, UserResponse currentUser) {
        if (entity.getVisibility() == CompetitionVisibility.PUBLIC) {
            return true;
        }
        // 未登录用户看不到 PRIVATE
        if (currentUser == null) {
            return false;
        }
        // 管理员可见全部
        if ("ADMIN".equals(currentUser.role())) {
            return true;
        }
        // 创建者可见自己的
        return currentUser.id().equals(entity.getCreatorId());
    }

    /**
     * 所有权校验：管理员或创建者才能操作
     */
    private void checkOwnership(CompetitionEntity comp) {
        UserResponse currentUser = AuthContext.get();
        if (currentUser == null) {
            throw new IllegalStateException("未认证，无法操作");
        }
        if ("ADMIN".equals(currentUser.role())) {
            return;
        }
        if (!currentUser.id().equals(comp.getCreatorId())) {
            throw new IllegalStateException("无权操作该赛事");
        }
    }
}
