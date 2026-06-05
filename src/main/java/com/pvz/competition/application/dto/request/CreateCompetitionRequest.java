package com.pvz.competition.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateCompetitionRequest(
        @NotBlank String name
) {}
