package com.pvz.competition.interfaces.rest;

import com.pvz.competition.application.dto.request.CreateCompetitionRequest;
import com.pvz.competition.application.dto.request.CreateStageRequest;
import com.pvz.competition.application.dto.request.RegisterPlayerRequest;
import com.pvz.competition.application.dto.response.CompetitionResponse;
import com.pvz.competition.application.dto.response.PlayerResponse;
import com.pvz.competition.application.dto.response.StageSummaryResponse;
import com.pvz.competition.application.service.CompetitionService;
import com.pvz.competition.interfaces.rest.auth.RequireRole;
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
    @RequireRole({"ORGANIZER"})
    public CompetitionResponse create(@Valid @RequestBody CreateCompetitionRequest request) {
        return competitionService.createCompetition(request);
    }

    @GetMapping("/{id}")
    public CompetitionResponse get(@PathVariable UUID id) {
        return competitionService.getCompetition(id);
    }

    @PostMapping("/{id}/stages")
    @ResponseStatus(HttpStatus.CREATED)
    @RequireRole({"ORGANIZER"})
    public StageSummaryResponse addStage(@PathVariable UUID id,
                                          @Valid @RequestBody CreateStageRequest request) {
        return competitionService.addStage(id, request);
    }

    @PostMapping("/{id}/open-registration")
    @RequireRole({"ORGANIZER"})
    public CompetitionResponse openRegistration(@PathVariable UUID id) {
        return competitionService.openRegistration(id);
    }

    @PostMapping("/{id}/register")
    @RequireRole({"ORGANIZER"})
    public CompetitionResponse registerPlayer(@PathVariable UUID id,
                                                @Valid @RequestBody RegisterPlayerRequest request) {
        return competitionService.registerPlayer(id, request);
    }

    @PostMapping("/{id}/start")
    @RequireRole({"ORGANIZER"})
    public CompetitionResponse start(@PathVariable UUID id) {
        return competitionService.startCompetition(id);
    }

    @PostMapping("/{id}/advance")
    @RequireRole({"ORGANIZER"})
    public CompetitionResponse advance(@PathVariable UUID id) {
        return competitionService.advanceToNextStage(id);
    }

    @GetMapping("/{id}/rankings")
    public List<PlayerResponse> rankings(@PathVariable UUID id) {
        return competitionService.getRankings(id);
    }

    @PostMapping("/{id}/publish")
    @RequireRole({"ORGANIZER"})
    public CompetitionResponse publish(@PathVariable UUID id) {
        return competitionService.publishCompetition(id);
    }
}
