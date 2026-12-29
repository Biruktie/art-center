package com.artcenter.identity.api;

import com.artcenter.identity.domain.RoleAuthorizationHistoryEntry;

import java.time.Instant;
import java.util.UUID;

public record RoleAuthorizationHistoryResponse(
        UUID id,
        UUID userId,
        String roleType,
        String action,
        String previousState,
        String newState,
        UUID actorId,
        String reason,
        Instant createdAt
) {
    public static RoleAuthorizationHistoryResponse from(RoleAuthorizationHistoryEntry entry) {
        return new RoleAuthorizationHistoryResponse(
                entry.getId(),
                entry.getUserId(),
                entry.getRoleType(),
                entry.getAction(),
                entry.getPreviousState(),
                entry.getNewState(),
                entry.getActorId(),
                entry.getReason(),
                entry.getCreatedAt()
        );
    }
}
