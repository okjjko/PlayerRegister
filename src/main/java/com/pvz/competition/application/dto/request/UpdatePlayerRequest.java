package com.pvz.competition.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdatePlayerRequest(
        @NotBlank String name,
        String team,
        String contact
) {}
