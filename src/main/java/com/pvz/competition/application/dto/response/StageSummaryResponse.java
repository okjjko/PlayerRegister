package com.pvz.competition.application.dto.response;

import java.util.UUID;

public record StageSummaryResponse(
        UUID id,
        String name,
        int order,
        String status,
        String type
) {}
