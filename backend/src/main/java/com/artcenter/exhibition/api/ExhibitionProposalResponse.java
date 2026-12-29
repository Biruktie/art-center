package com.artcenter.exhibition.api;

import java.time.Instant;
import java.util.UUID;

public record ExhibitionProposalResponse(
        UUID id, UUID proposerId, String title, String description,
        String format, String proposedDetails, String status, Instant createdAt
) { }
