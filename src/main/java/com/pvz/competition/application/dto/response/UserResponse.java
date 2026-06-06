package com.pvz.competition.application.dto.response;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String displayName,
        String role
) {}
