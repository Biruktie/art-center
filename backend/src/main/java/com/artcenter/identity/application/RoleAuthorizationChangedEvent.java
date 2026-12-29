package com.artcenter.identity.application;

import java.time.Instant;
import java.util.UUID;

/**
 * Published when an administrator suspends, revokes, or reinstates a professional role (ART-31).
 */
public record RoleAuthorizationChangedEvent(
        UUID userId,
        String roleType,
        String action,
        String previousState,
        String newState,
        UUID actorId,
        String reason,
        Instant occurredAt
) {
}
