package com.pvz.competition.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateVenueRequest(
        @NotBlank String name,
        String location
) {}
