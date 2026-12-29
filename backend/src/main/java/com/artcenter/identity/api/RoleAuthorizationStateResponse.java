package com.artcenter.identity.api;

import java.time.Instant;
import java.util.UUID;

public record RoleAuthorizationStateResponse(
        UUID userId,
        String roleType,
        String previousState,
        String authorizationState,
        String action,
        UUID actorId,
        String reason,
        String accountStatus,
        Instant updatedAt
) {
}
