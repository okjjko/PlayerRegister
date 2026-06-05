package com.pvz.competition.application.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RegisterPlayerRequest(
        @NotNull UUID playerId
) {}
