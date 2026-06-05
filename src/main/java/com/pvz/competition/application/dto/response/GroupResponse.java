package com.pvz.competition.application.dto.response;

import java.util.List;
import java.util.UUID;

public record GroupResponse(
        UUID id,
        String name,
        List<PlayerResponse> players,
        List<StandingResponse> standings,
        List<MatchResponse> matches
) {}

record StandingResponse(
        PlayerResponse player,
        int wins,
        double score
) {}
