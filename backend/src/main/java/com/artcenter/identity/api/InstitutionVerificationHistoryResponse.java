package com.artcenter.identity.api;

import com.artcenter.identity.domain.InstitutionVerificationHistoryEntry;

import java.time.Instant;
import java.util.UUID;

public record InstitutionVerificationHistoryResponse(
        UUID id,
        UUID institutionId,
        UUID actorId,
        String action,
        String previousStatus,
        String newStatus,
        String reason,
        Instant createdAt
) {
    public static InstitutionVerificationHistoryResponse from(InstitutionVerificationHistoryEntry entry) {
        return new InstitutionVerificationHistoryResponse(
                entry.getId(),
                entry.getInstitutionId(),
                entry.getActorId(),
                entry.getAction(),
                entry.getPreviousStatus(),
                entry.getNewStatus(),
                entry.getReason(),
                entry.getCreatedAt()
        );
    }
}
