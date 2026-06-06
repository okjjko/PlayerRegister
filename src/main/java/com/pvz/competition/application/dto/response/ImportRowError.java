package com.pvz.competition.application.dto.response;

public record ImportRowError(
        int rowNumber,
        String rowData,
        String reason
) {}
