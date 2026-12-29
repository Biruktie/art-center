package com.artcenter.identity.api;

import com.artcenter.identity.application.ArtistAuthorizationLifecycleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Endpoints for suspended artists requesting reinstatement and admins deciding requests (ART-32).
 */
@RestController
@Tag(name = "Onboarding", description = "Artist reinstatement requests and administrative review")
public class ArtistReinstatementController {

    private final ArtistAuthorizationLifecycleService lifecycleService;

    public ArtistReinstatementController(ArtistAuthorizationLifecycleService lifecycleService) {
        this.lifecycleService = lifecycleService;
    }

    @PostMapping("/api/v1/onboarding/artist/reinstatement")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Submit a reinstatement request after artist suspension (ART-32)")
    public ReinstatementRequestResponse submitReinstatement(
            @Valid @RequestBody ReinstatementRequestDto request
    ) {
        return lifecycleService.submitReinstatement(request);
    }

    @GetMapping("/api/v1/onboarding/artist/reinstatement")
    @Operation(summary = "Get the caller's latest artist reinstatement request (ART-32)")
    public ReinstatementRequestResponse getMyReinstatement() {
        return lifecycleService.getMyLatestReinstatement();
    }

    @GetMapping("/api/v1/admin/reinstatements")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List artist reinstatement requests for admin review (ART-32)")
    public Page<ReinstatementRequestResponse> listReinstatements(
            @RequestParam(defaultValue = "PENDING") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return lifecycleService.listReinstatements(status, page, size);
    }

    @PostMapping("/api/v1/admin/reinstatements/{requestId}/decision")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Approve or reject a pending artist reinstatement request (ART-32)")
    public ReinstatementRequestResponse decideReinstatement(
            @PathVariable UUID requestId,
            @Valid @RequestBody IdentityAdminDecisionRequest request
    ) {
        return lifecycleService.decideReinstatement(requestId, request.decision(), request.reason());
    }
}
