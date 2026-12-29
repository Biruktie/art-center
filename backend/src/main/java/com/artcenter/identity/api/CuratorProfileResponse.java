package com.artcenter.identity.api;

import com.artcenter.identity.domain.CuratorProfile;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CuratorProfileResponse(
        UUID userId,
        String curatorialBio,
        String affiliatedInstitution,
        List<String> portfolioUrls,
        List<ProfessionalCredentialBadgeResponse> badges,
        Instant authorizedAt,
        Instant updatedAt
) {
    public static CuratorProfileResponse from(CuratorProfile profile) {
        return new CuratorProfileResponse(
                profile.getUserId(),
                profile.getCuratorialBio(),
                profile.getAffiliatedInstitution(),
                profile.getPortfolioUrls(),
                List.of(new ProfessionalCredentialBadgeResponse(
                        "CURATOR", "Authorized Curator", "APPROVED", ProfessionalCredentialBadgeResponse.SCOPE)),
                profile.getAuthorizedAt(),
                profile.getUpdatedAt()
        );
    }
}
