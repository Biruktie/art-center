package com.artcenter.identity.application;

import com.artcenter.identity.domain.ApplicationStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Published when an admin approves or rejects a curator authorization application (ART-66).
 */
public record CuratorApplicationDecisionEvent(
        UUID applicationId,
        UUID applicantId,
        UUID reviewerId,
        ApplicationStatus decision,
        String note,
        Instant reviewedAt
) {
}
