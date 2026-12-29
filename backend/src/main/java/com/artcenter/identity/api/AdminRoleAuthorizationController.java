package com.artcenter.identity.api;

import com.artcenter.identity.application.ArtistAuthorizationLifecycleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Administrative endpoints for suspending, revoking, or reinstating professional roles (ART-31).
 */
@RestController
@RequestMapping("/api/v1/admin/roles")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Platform governance and role authorization lifecycle")
public class AdminRoleAuthorizationController {

    private final ArtistAuthorizationLifecycleService lifecycleService;

    public AdminRoleAuthorizationController(ArtistAuthorizationLifecycleService lifecycleService) {
        this.lifecycleService = lifecycleService;
    }

    @PostMapping("/{userId}/revoke")
    @Operation(summary = "Suspend, revoke, or reinstate a professional role without changing account login status (ART-31)")
    public RoleAuthorizationStateResponse applyRoleAction(
            @PathVariable UUID userId,
            @Valid @RequestBody RoleActionRequest request
    ) {
        return lifecycleService.applyRoleAction(userId, request);
    }

    @GetMapping("/{userId}/history")
    @Operation(summary = "Retrieve professional role authorization transition history (ART-31)")
    public List<RoleAuthorizationHistoryResponse> getRoleHistory(
            @PathVariable UUID userId,
            @RequestParam(required = false) String roleType
    ) {
        return lifecycleService.getRoleHistory(userId, roleType);
    }
}
