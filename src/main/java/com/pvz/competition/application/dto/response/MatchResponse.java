package com.pvz.competition.application.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record MatchResponse(
        UUID id,
        PlayerResponse player1,
        PlayerResponse player2,
        String format,
        String status,
        LocalDateTime scheduledTime,
        PlayerResponse winner
) {}
