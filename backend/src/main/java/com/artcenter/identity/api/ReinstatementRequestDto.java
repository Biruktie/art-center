package com.artcenter.identity.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for submitting an artist reinstatement request (ART-32).
 */
public record ReinstatementRequestDto(
        @NotBlank(message = "An explanation is required.")
        @Size(min = 20, max = 2000, message = "Explanation must be between 20 and 2000 characters.")
        String explanation,
        @Size(max = 10, message = "At most 10 supporting links may be provided.")
        List<String> supportingUrls
) {
}
