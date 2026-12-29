package com.artcenter.identity.application;

import com.artcenter.identity.domain.ApplicationStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Published when an administrator approves or rejects an artist reinstatement request (ART-32).
 */
public record ArtistReinstatementDecisionEvent(
        UUID requestId,
        UUID artistId,
        UUID reviewerId,
        ApplicationStatus decision,
        String reason,
        Instant reviewedAt
) {
}
