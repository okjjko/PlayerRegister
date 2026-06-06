package com.pvz.competition.application.dto.request;

import jakarta.validation.constraints.NotNull;

public record ReviewApplicationRequest(
        @NotNull Boolean approved,
        String reviewNote
) {}
