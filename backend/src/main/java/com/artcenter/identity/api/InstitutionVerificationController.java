package com.artcenter.identity.api;

import com.artcenter.identity.application.InstitutionVerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Endpoints for submitting and reviewing institutional verification requests (ART-68, FR-GOV-004).
 */
@RestController
@Tag(name = "Onboarding", description = "Institutional verification submission and admin review")
public class InstitutionVerificationController {

    private final InstitutionVerificationService verificationService;

    public InstitutionVerificationController(InstitutionVerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @PostMapping("/api/v1/institutions/{institutionId}/verification")
    @Operation(summary = "Submit supporting documents for institutional verification (ART-68)")
    public InstitutionVerificationSummaryResponse submitVerification(
            @PathVariable UUID institutionId,
            @Valid @RequestBody InstitutionVerificationRequest request
    ) {
        return verificationService.submitVerification(institutionId, request);
    }

    @GetMapping("/api/v1/admin/institutions/verifications")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List institutional verification requests for admin review (ART-68)")
    public Page<InstitutionVerificationSummaryResponse> listForReview(
            @RequestParam(defaultValue = "PENDING") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return verificationService.listForReview(status, page, size);
    }

    @PostMapping("/api/v1/admin/institutions/{institutionId}/verification/decision")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Approve or reject a pending institutional verification request (ART-68)")
    public InstitutionVerificationSummaryResponse decide(
            @PathVariable UUID institutionId,
            @Valid @RequestBody IdentityAdminDecisionRequest request
    ) {
        return verificationService.decide(institutionId, request.decision(), request.reason());
    }

    @GetMapping("/api/v1/admin/institutions/{institutionId}/verification/history")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Retrieve institutional verification decision history (ART-68)")
    public List<InstitutionVerificationHistoryResponse> getHistory(@PathVariable UUID institutionId) {
        return verificationService.getHistory(institutionId);
    }
}
