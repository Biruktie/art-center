package com.artcenter.identity.application;

import java.time.Instant;
import java.util.UUID;

/**
 * Published when a suspended artist submits a reinstatement request (ART-32).
 */
public record ArtistReinstatementSubmittedEvent(
        UUID requestId,
        UUID artistId,
        Instant submittedAt
) {
}
