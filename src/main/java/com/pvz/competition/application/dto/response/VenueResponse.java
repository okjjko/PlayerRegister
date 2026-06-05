package com.pvz.competition.application.dto.response;

import java.util.List;
import java.util.UUID;

public record VenueResponse(
        UUID id,
        String name,
        String location,
        List<TrackResponse> tracks
) {}
