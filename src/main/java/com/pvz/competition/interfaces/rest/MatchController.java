package com.pvz.competition.interfaces.rest;

import com.pvz.competition.application.dto.request.RecordMatchResultRequest;
import com.pvz.competition.application.dto.response.MatchResponse;
import com.pvz.competition.application.service.MatchService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/matches")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @GetMapping("/{id}")
    public MatchResponse get(@PathVariable UUID id) {
        return matchService.getMatch(id);
    }

    @PostMapping("/{id}/start")
    public MatchResponse start(@PathVariable UUID id) {
        return matchService.startMatch(id);
    }

    @PostMapping("/{id}/result")
    public MatchResponse recordResult(@PathVariable UUID id,
                                       @Valid @RequestBody RecordMatchResultRequest request) {
        return matchService.recordResult(id, request);
    }
}
