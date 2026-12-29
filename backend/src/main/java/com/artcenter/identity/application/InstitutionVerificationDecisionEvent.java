package com.artcenter.identity.application;

import com.artcenter.identity.domain.VerificationStatus;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Published when an admin approves or rejects an institutional verification request (ART-68).
 */
public record InstitutionVerificationDecisionEvent(
        UUID institutionId,
        String institutionName,
        Set<UUID> recipientIds,
        UUID reviewerId,
        VerificationStatus newStatus,
        String decision,
        String reason,
        Instant reviewedAt
) {
}
