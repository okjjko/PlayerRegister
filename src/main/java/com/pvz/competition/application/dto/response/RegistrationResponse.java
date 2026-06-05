package com.pvz.competition.application.dto.response;

import java.util.UUID;

public record RegistrationResponse(
        UUID id,
        PlayerResponse player,
        TrackResponse track,
        String status,
        int seedRank
) {}
