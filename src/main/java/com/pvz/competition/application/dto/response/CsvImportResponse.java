package com.pvz.competition.application.dto.response;

import java.util.List;

public record CsvImportResponse(
        int totalRows,
        int successCount,
        int failedCount,
        List<ImportedPlayerResult> imported,
        List<ImportRowError> errors
) {}
