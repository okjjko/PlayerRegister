package com.pvz.competition.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record SubmitApplicationRequest(
        @NotBlank String reason,
        String contact
) {}
