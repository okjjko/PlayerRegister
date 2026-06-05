package com.pvz.competition.application.dto.response;

import java.util.UUID;

public record TrackResponse(
        UUID id,
        String name,
        int capacity,
        String status
) {}
