package com.pvz.competition.application.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record ApplicationResponse(
        UUID id,
        String reason,
        String contact,
        String status,
        String credential,
        String reviewNote,
        UUID reviewedBy,
        LocalDateTime reviewedAt,
        LocalDateTime createdAt
) {}
