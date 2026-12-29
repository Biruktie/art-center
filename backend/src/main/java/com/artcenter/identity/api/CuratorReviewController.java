package com.artcenter.identity.api;

import com.artcenter.identity.application.CuratorApplicationReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Admin review endpoints and public curator profile endpoint (ART-66, FR-GOV-002).
 */
@RestController
@Tag(name = "Onboarding", description = "Curator authorization review and public curator profiles")
public class CuratorReviewController {

    private final CuratorApplicationReviewService reviewService;

    public CuratorReviewController(CuratorApplicationReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/api/v1/admin/curator-applications/{applicationId}/decision")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Approve or reject a pending curator authorization application (ART-66)")
    public CuratorApplicationResponse decide(
            @PathVariable UUID applicationId,
            @Valid @RequestBody IdentityAdminDecisionRequest request
    ) {
        return reviewService.decide(applicationId, request.decision(), request.reason());
    }

    @GetMapping("/api/v1/admin/curator-applications/{applicationId}/history")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Retrieve decision history for a curator application (ART-66)")
    public List<CuratorApplicationHistoryResponse> getHistory(@PathVariable UUID applicationId) {
        return reviewService.getHistory(applicationId);
    }

    @GetMapping("/api/v1/curators/{userId}")
    @Operation(summary = "Retrieve an authorized curator's public profile (ART-66)")
    public CuratorProfileResponse getPublicProfile(@PathVariable UUID userId) {
        return reviewService.getPublicProfile(userId);
    }
}
