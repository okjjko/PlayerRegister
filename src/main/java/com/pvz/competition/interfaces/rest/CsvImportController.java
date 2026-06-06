package com.pvz.competition.interfaces.rest;

import com.pvz.competition.application.dto.response.CsvImportResponse;
import com.pvz.competition.application.service.CsvImportService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class CsvImportController {

    private final CsvImportService csvImportService;

    public CsvImportController(CsvImportService csvImportService) {
        this.csvImportService = csvImportService;
    }

    @PostMapping("/tracks/{trackId}/import-csv")
    public CsvImportResponse importCsv(@PathVariable UUID trackId,
                                       @RequestParam("file") MultipartFile file) {
        return csvImportService.importPlayersAndRegister(trackId, file);
    }
}
