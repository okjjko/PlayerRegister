package com.pvz.competition.application.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RecordMatchResultRequest(
        @NotNull UUID winnerId,
        Double score1,
        Double score2
) {}
