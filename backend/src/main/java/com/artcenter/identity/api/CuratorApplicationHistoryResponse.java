package com.artcenter.identity.api;

import com.artcenter.identity.domain.CuratorApplicationHistoryEntry;

import java.time.Instant;
import java.util.UUID;

public record CuratorApplicationHistoryResponse(
        UUID id,
        UUID applicationId,
        UUID actorId,
        String action,
        String previousStatus,
        String newStatus,
        String reason,
        Instant createdAt
) {
    public static CuratorApplicationHistoryResponse from(CuratorApplicationHistoryEntry entry) {
        return new CuratorApplicationHistoryResponse(
                entry.getId(),
                entry.getApplicationId(),
                entry.getActorId(),
                entry.getAction(),
                entry.getPreviousStatus(),
                entry.getNewStatus(),
                entry.getReason(),
                entry.getCreatedAt()
        );
    }
}
