package com.artcenter.exhibition.api;

import java.time.Instant;
import java.util.UUID;

public record ExhibitionResponse(
        UUID id, String title, String description, String format,
        String organizerType, UUID organizerId, UUID createdById,
        UUID assignedCuratorId, String visibility, String status,
        Instant startsAt, Instant endsAt, boolean openCall,
        Instant createdAt, Instant updatedAt
) { }
