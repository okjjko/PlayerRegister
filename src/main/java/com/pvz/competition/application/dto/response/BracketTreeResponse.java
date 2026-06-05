package com.pvz.competition.application.dto.response;

import java.util.List;
import java.util.UUID;

public record BracketTreeResponse(
        UUID id,
        int totalRounds,
        BracketNodeResponse rootNode
) {}

record BracketNodeResponse(
        UUID id,
        int round,
        int position,
        PlayerResponse seededPlayer,
        MatchResponse match,
        BracketNodeResponse leftChild,
        BracketNodeResponse rightChild
) {}
