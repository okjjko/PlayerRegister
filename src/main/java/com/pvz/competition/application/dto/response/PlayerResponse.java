package com.pvz.competition.application.dto.response;

import java.util.UUID;

public record PlayerResponse(
        UUID id,
        String name,
        String team,
        String contact
) {}
