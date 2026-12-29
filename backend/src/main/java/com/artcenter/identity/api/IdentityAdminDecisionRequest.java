package com.artcenter.identity.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Reusable admin decision body inside identity module (ART-32, ART-66, ART-68).
 */
public record IdentityAdminDecisionRequest(
        @NotBlank(message = "Decision is required (APPROVE or REJECT).")
        String decision,
        @Size(max = 1000, message = "Reason cannot exceed 1000 characters.")
        String reason
) {
}
