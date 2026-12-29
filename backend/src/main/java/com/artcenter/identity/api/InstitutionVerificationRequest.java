package com.artcenter.identity.api;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for an institution representative submitting verification materials (ART-68).
 */
public record InstitutionVerificationRequest(
        @NotEmpty(message = "At least one supporting document URL or asset path is required.")
        @Size(max = 10, message = "At most 10 supporting documents may be attached.")
        List<String> supportingUrls,
        @Size(max = 1000, message = "Note cannot exceed 1000 characters.")
        String note
) {
}
