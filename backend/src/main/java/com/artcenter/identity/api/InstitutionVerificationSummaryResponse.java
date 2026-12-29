package com.artcenter.identity.api;

import com.artcenter.identity.domain.Institution;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Admin review projection of an institution verification request including supporting materials (ART-68).
 */
public record InstitutionVerificationSummaryResponse(
        UUID institutionId,
        String name,
        String institutionType,
        String location,
        String description,
        String websiteUrl,
        String verificationStatus,
        List<String> supportingDocuments,
        String verificationNote,
        Instant verificationSubmittedAt,
        UUID verifiedById,
        Instant verifiedAt,
        UUID createdById
) {
    public static InstitutionVerificationSummaryResponse from(Institution inst) {
        return new InstitutionVerificationSummaryResponse(
                inst.getId(),
                inst.getName(),
                inst.getInstitutionType().name(),
                inst.getLocation(),
                inst.getDescription(),
                inst.getWebsiteUrl(),
                inst.getVerificationStatus().name(),
                inst.getSupportingDocuments(),
                inst.getVerificationNote(),
                inst.getVerificationSubmittedAt(),
                inst.getVerifiedById(),
                inst.getVerifiedAt(),
                inst.getCreatedById()
        );
    }
}
