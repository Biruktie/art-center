package com.artcenter.identity.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for suspending, revoking, or reinstating a professional role (ART-31).
 */
public record RoleActionRequest(
        @NotBlank(message = "Role type is required.")
        String roleType,
        @NotBlank(message = "Action is required (SUSPEND, REVOKE, or REINSTATE).")
        String action,
        @NotBlank(message = "A reason is required for role authorization changes.")
        @Size(min = 5, max = 1000, message = "Reason must be between 5 and 1000 characters.")
        String reason
) {
}
