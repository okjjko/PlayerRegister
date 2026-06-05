package com.pvz.competition.interfaces.rest;

import com.pvz.competition.application.dto.request.RegisterPlayerRequest;
import com.pvz.competition.application.dto.response.RegistrationResponse;
import com.pvz.competition.application.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/tracks/{trackId}/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistrationResponse register(@PathVariable UUID trackId,
                                          @Valid @RequestBody RegisterPlayerRequest request) {
        return registrationService.registerPlayerToTrack(trackId, request);
    }

    @PutMapping("/registrations/{id}/confirm")
    public RegistrationResponse confirm(@PathVariable UUID id) {
        return registrationService.confirmRegistration(id);
    }

    @PutMapping("/registrations/{id}/cancel")
    public RegistrationResponse cancel(@PathVariable UUID id) {
        return registrationService.cancelRegistration(id);
    }

    @GetMapping("/tracks/{trackId}/registrations")
    public List<RegistrationResponse> listByTrack(@PathVariable UUID trackId) {
        return registrationService.listByTrack(trackId);
    }
}
