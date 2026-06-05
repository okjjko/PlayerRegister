package com.pvz.competition.application.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record AddTrackRequest(
        @NotBlank String name,
        @Min(1) int capacity
) {}
