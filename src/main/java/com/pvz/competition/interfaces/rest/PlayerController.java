package com.pvz.competition.interfaces.rest;

import com.pvz.competition.application.dto.request.CreatePlayerRequest;
import com.pvz.competition.application.dto.request.UpdatePlayerRequest;
import com.pvz.competition.application.dto.response.PlayerResponse;
import com.pvz.competition.application.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/players")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    public List<PlayerResponse> list() {
        return playerService.listPlayers();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlayerResponse create(@Valid @RequestBody CreatePlayerRequest request) {
        return playerService.createPlayer(request);
    }

    @GetMapping("/{id}")
    public PlayerResponse get(@PathVariable UUID id) {
        return playerService.getPlayer(id);
    }

    @PutMapping("/{id}")
    public PlayerResponse update(@PathVariable UUID id, @Valid @RequestBody UpdatePlayerRequest request) {
        return playerService.updatePlayer(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        playerService.deletePlayer(id);
    }
}
