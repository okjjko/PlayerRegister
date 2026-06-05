package com.pvz.competition.interfaces.rest;

import com.pvz.competition.application.dto.request.CreateCompetitionRequest;
import com.pvz.competition.application.dto.request.CreateStageRequest;
import com.pvz.competition.application.dto.request.RegisterPlayerRequest;
import com.pvz.competition.application.dto.response.CompetitionResponse;
import com.pvz.competition.application.dto.response.PlayerResponse;
import com.pvz.competition.application.dto.response.StageSummaryResponse;
import com.pvz.competition.application.service.CompetitionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/competitions")
public class CompetitionController {

    private final CompetitionService competitionService;

    public CompetitionController(CompetitionService competitionService) {
        this.competitionService = competitionService;
    }

    @GetMapping
    public List<CompetitionResponse> list() {
        return competitionService.listCompetitions();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompetitionResponse create(@Valid @RequestBody CreateCompetitionRequest request) {
        return competitionService.createCompetition(request);
    }

    @GetMapping("/{id}")
    public CompetitionResponse get(@PathVariable UUID id) {
        return competitionService.getCompetition(id);
    }

    @PostMapping("/{id}/stages")
    @ResponseStatus(HttpStatus.CREATED)
    public StageSummaryResponse addStage(@PathVariable UUID id,
                                          @Valid @RequestBody CreateStageRequest request) {
        return competitionService.addStage(id, request);
    }

    @PostMapping("/{id}/open-registration")
    public CompetitionResponse openRegistration(@PathVariable UUID id) {
        return competitionService.openRegistration(id);
    }

    @PostMapping("/{id}/register")
    public CompetitionResponse registerPlayer(@PathVariable UUID id,
                                                @Valid @RequestBody RegisterPlayerRequest request) {
        return competitionService.registerPlayer(id, request);
    }

    @PostMapping("/{id}/start")
    public CompetitionResponse start(@PathVariable UUID id) {
        return competitionService.startCompetition(id);
    }

    @PostMapping("/{id}/advance")
    public CompetitionResponse advance(@PathVariable UUID id) {
        return competitionService.advanceToNextStage(id);
    }

    @GetMapping("/{id}/rankings")
    public List<PlayerResponse> rankings(@PathVariable UUID id) {
        return competitionService.getRankings(id);
    }
}
