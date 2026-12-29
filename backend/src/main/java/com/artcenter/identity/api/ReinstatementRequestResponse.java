package com.artcenter.identity.api;

import com.artcenter.identity.domain.ArtistReinstatementRequest;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReinstatementRequestResponse(
        UUID id,
        UUID artistId,
        String explanation,
        List<String> supportingUrls,
        String status,
        UUID reviewerId,
        String reviewerNote,
        Instant submittedAt,
        Instant reviewedAt
) {
    public static ReinstatementRequestResponse from(ArtistReinstatementRequest request) {
        return new ReinstatementRequestResponse(
                request.getId(),
                request.getArtistId(),
                request.getExplanation(),
                request.getSupportingUrls(),
                request.getStatus().name(),
                request.getReviewerId(),
                request.getReviewerNote(),
                request.getSubmittedAt(),
                request.getReviewedAt()
        );
    }
}
