package com.pvz.competition.application.dto.response;

import java.util.List;
import java.util.UUID;

public record CompetitionResponse(
        UUID id,
        String name,
        String status,
        String visibility,
        UUID creatorId,
        List<StageSummaryResponse> stages,
        List<PlayerResponse> registeredPlayers
) {}
