package com.pvz.competition.application.dto.response;

import java.util.UUID;

public record ImportedPlayerResult(
        int rowNumber,
        UUID playerId,
        String name,
        String team,
        UUID registrationId
) {}
