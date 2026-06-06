package com.pvz.competition.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ActivateRequest(
        @NotBlank String credential,
        @NotBlank String displayName
) {}
