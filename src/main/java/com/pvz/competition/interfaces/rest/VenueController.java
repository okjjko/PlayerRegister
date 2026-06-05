package com.pvz.competition.interfaces.rest;

import com.pvz.competition.application.dto.request.AddTrackRequest;
import com.pvz.competition.application.dto.request.CreateVenueRequest;
import com.pvz.competition.application.dto.request.UpdateVenueRequest;
import com.pvz.competition.application.dto.response.TrackResponse;
import com.pvz.competition.application.dto.response.VenueResponse;
import com.pvz.competition.application.service.VenueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/venues")
public class VenueController {

    private final VenueService venueService;

    public VenueController(VenueService venueService) {
        this.venueService = venueService;
    }

    @GetMapping
    public List<VenueResponse> list() {
        return venueService.listVenues();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VenueResponse create(@Valid @RequestBody CreateVenueRequest request) {
        return venueService.createVenue(request);
    }

    @GetMapping("/{id}")
    public VenueResponse get(@PathVariable UUID id) {
        return venueService.getVenue(id);
    }

    @PutMapping("/{id}")
    public VenueResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateVenueRequest request) {
        return venueService.updateVenue(id, request);
    }

    @PostMapping("/{id}/tracks")
    @ResponseStatus(HttpStatus.CREATED)
    public TrackResponse addTrack(@PathVariable UUID id, @Valid @RequestBody AddTrackRequest request) {
        return venueService.addTrack(id, request);
    }
}
