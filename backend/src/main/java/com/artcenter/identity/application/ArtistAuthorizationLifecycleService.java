package com.artcenter.identity.application;

import com.artcenter.admin.application.AuditTrailPort;
import com.artcenter.common.exception.DomainException;
import com.artcenter.identity.api.ReinstatementRequestDto;
import com.artcenter.identity.api.ReinstatementRequestResponse;
import com.artcenter.identity.api.RoleActionRequest;
import com.artcenter.identity.api.RoleAuthorizationHistoryResponse;
import com.artcenter.identity.api.RoleAuthorizationStateResponse;
import com.artcenter.identity.domain.ApplicationStatus;
import com.artcenter.identity.domain.ArtistReinstatementRequest;
import com.artcenter.identity.domain.RoleAuthorizationHistoryEntry;
import com.artcenter.identity.domain.UserAccount;
import com.artcenter.identity.domain.UserRole;
import com.artcenter.identity.infrastructure.ArtistReinstatementRequestRepository;
import com.artcenter.identity.infrastructure.RoleAuthorizationHistoryRepository;
import com.artcenter.identity.infrastructure.UserAccountRepository;
import com.artcenter.identity.infrastructure.UserRoleRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Manages professional role suspension, revocation, and artist reinstatement workflows
 * (ART-31 / FR-ART-006, ART-32 / FR-ART-007).
 *
 * <p>Strictly scoped to role authorization ({@code user_roles}); never modifies
 * {@code user_accounts.account_status} so general user accounts remain separate.
 */
@Service
public class ArtistAuthorizationLifecycleService {

    private static final String ARTIST_ROLE = "ARTIST";
    private static final String ACTIVE = "ACTIVE";
    private static final String SUSPENDED = "SUSPENDED";
    private static final String REVOKED = "REVOKED";
    private static final Set<String> MANAGEABLE_ROLES = Set.of("ARTIST", "CURATOR", "INSTITUTION_REP");

    private final CurrentUserPort currentUserPort;
    private final UserAccountRepository userAccountRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleAuthorizationHistoryRepository historyRepository;
    private final ArtistReinstatementRequestRepository reinstatementRepository;
    private final AuditTrailPort auditTrailPort;
    private final ApplicationEventPublisher eventPublisher;

    public ArtistAuthorizationLifecycleService(
            CurrentUserPort currentUserPort,
            UserAccountRepository userAccountRepository,
            UserRoleRepository userRoleRepository,
            RoleAuthorizationHistoryRepository historyRepository,
            ArtistReinstatementRequestRepository reinstatementRepository,
            AuditTrailPort auditTrailPort,
            ApplicationEventPublisher eventPublisher
    ) {
        this.currentUserPort = currentUserPort;
        this.userAccountRepository = userAccountRepository;
        this.userRoleRepository = userRoleRepository;
        this.historyRepository = historyRepository;
        this.reinstatementRepository = reinstatementRepository;
        this.auditTrailPort = auditTrailPort;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public RoleAuthorizationStateResponse applyRoleAction(UUID targetUserId, RoleActionRequest request) {
        AuthenticatedUserSummary admin = requireAdmin();
        String roleType = normalizeRole(request.roleType());
        String action = normalizeAction(request.action());
        String reason = requireReason(request.reason(), "A reason of at least 5 characters is required.");

        UserAccount account = userAccountRepository.findById(targetUserId)
                .orElseThrow(() -> new DomainException(
                        HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", "Target user account was not found."));

        UserRole role = userRoleRepository.findByUserIdAndRoleType(targetUserId, roleType)
                .orElseThrow(() -> new DomainException(
                        HttpStatus.NOT_FOUND, "ROLE_NOT_FOUND",
                        "Target user does not hold the " + roleType + " role."));

        String previousState = role.getAuthorizationState();
        String targetState = switch (action) {
            case "SUSPEND" -> SUSPENDED;
            case "REVOKE" -> REVOKED;
            case "REINSTATE" -> ACTIVE;
            default -> throw new DomainException(
                    HttpStatus.BAD_REQUEST, "INVALID_ROLE_ACTION",
                    "Action must be SUSPEND, REVOKE, or REINSTATE.");
        };

        if (REVOKED.equals(previousState) && !"REVOKE".equals(action)) {
            throw new DomainException(
                    HttpStatus.CONFLICT, "ROLE_PERMANENTLY_REVOKED",
                    "A permanently revoked role cannot be suspended or reinstated.");
        }
        if (targetState.equals(previousState)) {
            throw new DomainException(
                    HttpStatus.CONFLICT, "ROLE_STATE_UNCHANGED",
                    "Role " + roleType + " is already " + targetState + ".");
        }
        if ("REINSTATE".equals(action) && !SUSPENDED.equals(previousState)) {
            throw new DomainException(
                    HttpStatus.CONFLICT, "ROLE_NOT_SUSPENDED",
                    "Only a suspended role can be reinstated.");
        }

        // Only user_roles changes; account.accountStatus is intentionally untouched.
        role.changeAuthorizationState(targetState);
        userRoleRepository.save(role);

        Instant now = Instant.now();
        historyRepository.save(new RoleAuthorizationHistoryEntry(
                UUID.randomUUID(),
                targetUserId,
                roleType,
                action,
                previousState,
                targetState,
                admin.id(),
                reason
        ));

        auditTrailPort.record(
                admin.id(),
                "ROLE_AUTHORIZATION_" + action,
                "USER_ROLE",
                targetUserId + ":" + roleType,
                previousState,
                targetState,
                reason
        );

        eventPublisher.publishEvent(new RoleAuthorizationChangedEvent(
                targetUserId, roleType, action, previousState, targetState, admin.id(), reason, now));

        return new RoleAuthorizationStateResponse(
                targetUserId,
                roleType,
                previousState,
                targetState,
                action,
                admin.id(),
                reason,
                account.getAccountStatus(),
                now
        );
    }

    @Transactional(readOnly = true)
    public List<RoleAuthorizationHistoryResponse> getRoleHistory(UUID targetUserId, String roleTypeFilter) {
        requireAdmin();
        if (!userAccountRepository.existsById(targetUserId)) {
            throw new DomainException(
                    HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", "Target user account was not found.");
        }
        List<RoleAuthorizationHistoryEntry> entries;
        if (roleTypeFilter == null || roleTypeFilter.isBlank()) {
            entries = historyRepository.findAllByUserIdOrderByCreatedAtDesc(targetUserId);
        } else {
            entries = historyRepository.findAllByUserIdAndRoleTypeOrderByCreatedAtDesc(
                    targetUserId, normalizeRole(roleTypeFilter));
        }
        return entries.stream().map(RoleAuthorizationHistoryResponse::from).toList();
    }

    @Transactional
    public ReinstatementRequestResponse submitReinstatement(ReinstatementRequestDto request) {
        AuthenticatedUserSummary user = currentUserPort.requireCurrentUser();
        UserRole artistRole = userRoleRepository.findByUserIdAndRoleType(user.id(), ARTIST_ROLE)
                .orElseThrow(() -> new DomainException(
                        HttpStatus.FORBIDDEN, "ARTIST_ROLE_REQUIRED",
                        "Only a suspended artist can request artist reinstatement."));

        if (REVOKED.equals(artistRole.getAuthorizationState())) {
            throw new DomainException(
                    HttpStatus.CONFLICT, "ARTIST_AUTHORIZATION_REVOKED",
                    "Permanently revoked artist authorization is not eligible for reinstatement.");
        }
        if (!SUSPENDED.equals(artistRole.getAuthorizationState())) {
            throw new DomainException(
                    HttpStatus.CONFLICT, "ARTIST_NOT_SUSPENDED",
                    "Only a suspended artist authorization can request reinstatement.");
        }
        if (reinstatementRepository.existsByArtistIdAndStatus(user.id(), ApplicationStatus.PENDING)) {
            throw new DomainException(
                    HttpStatus.CONFLICT, "PENDING_REINSTATEMENT_EXISTS",
                    "You already have a pending reinstatement request under review.");
        }

        List<String> urls = normalizeSupportingUrls(request.supportingUrls());
        ArtistReinstatementRequest saved = reinstatementRepository.save(new ArtistReinstatementRequest(
                UUID.randomUUID(),
                user.id(),
                request.explanation().trim(),
                urls
        ));

        auditTrailPort.record(
                user.id(),
                "ARTIST_REINSTATEMENT_SUBMITTED",
                "artist_reinstatement_request",
                saved.getId().toString(),
                SUSPENDED,
                ApplicationStatus.PENDING.name(),
                "Artist submitted reinstatement request."
        );

        eventPublisher.publishEvent(new ArtistReinstatementSubmittedEvent(
                saved.getId(), user.id(), saved.getSubmittedAt()));

        return ReinstatementRequestResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public ReinstatementRequestResponse getMyLatestReinstatement() {
        AuthenticatedUserSummary user = currentUserPort.requireCurrentUser();
        ArtistReinstatementRequest latest = reinstatementRepository
                .findTopByArtistIdOrderBySubmittedAtDesc(user.id())
                .orElseThrow(() -> new DomainException(
                        HttpStatus.NOT_FOUND, "REINSTATEMENT_NOT_FOUND",
                        "No artist reinstatement request has been submitted for this account."));
        return ReinstatementRequestResponse.from(latest);
    }

    @Transactional(readOnly = true)
    public Page<ReinstatementRequestResponse> listReinstatements(String statusFilter, int page, int size) {
        requireAdmin();
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        PageRequest pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "submittedAt"));
        if (statusFilter == null || statusFilter.isBlank() || "ALL".equalsIgnoreCase(statusFilter)) {
            return reinstatementRepository.findAll(pageable).map(ReinstatementRequestResponse::from);
        }
        try {
            ApplicationStatus status = ApplicationStatus.valueOf(statusFilter.trim().toUpperCase(Locale.ROOT));
            return reinstatementRepository.findByStatus(status, pageable).map(ReinstatementRequestResponse::from);
        } catch (IllegalArgumentException ex) {
            throw new DomainException(
                    HttpStatus.BAD_REQUEST, "INVALID_STATUS_FILTER",
                    "Status must be ALL, PENDING, APPROVED, or REJECTED.");
        }
    }

    @Transactional
    public ReinstatementRequestResponse decideReinstatement(UUID requestId, String decisionRaw, String reasonRaw) {
        AuthenticatedUserSummary admin = requireAdmin();
        ArtistReinstatementRequest reinstatement = reinstatementRepository.findById(requestId)
                .orElseThrow(() -> new DomainException(
                        HttpStatus.NOT_FOUND, "REINSTATEMENT_NOT_FOUND",
                        "Artist reinstatement request was not found."));

        if (reinstatement.getStatus() != ApplicationStatus.PENDING) {
            throw new DomainException(
                    HttpStatus.CONFLICT, "REINSTATEMENT_ALREADY_DECIDED",
                    "Only pending reinstatement requests can be approved or rejected.");
        }

        String decision = decisionRaw == null ? "" : decisionRaw.trim().toUpperCase(Locale.ROOT);
        String reason = reasonRaw == null || reasonRaw.isBlank() ? null : reasonRaw.trim();
        UserRole artistRole = userRoleRepository.findByUserIdAndRoleType(reinstatement.getArtistId(), ARTIST_ROLE)
                .orElseThrow(() -> new DomainException(
                        HttpStatus.CONFLICT, "ARTIST_ROLE_MISSING",
                        "The artist role record for this user no longer exists."));

        String historyAction;
        String newRoleState;
        if ("APPROVE".equals(decision)) {
            if (REVOKED.equals(artistRole.getAuthorizationState())) {
                throw new DomainException(
                        HttpStatus.CONFLICT, "ARTIST_AUTHORIZATION_REVOKED",
                        "Permanently revoked artist authorization cannot be reinstated.");
            }
            if (!SUSPENDED.equals(artistRole.getAuthorizationState())) {
                throw new DomainException(
                        HttpStatus.CONFLICT, "ARTIST_NOT_SUSPENDED",
                        "Artist authorization is not currently suspended.");
            }
            String effectiveReason = reason == null ? "Reinstatement request approved." : reason;
            reinstatement.approve(admin.id(), effectiveReason);
            // Restore artist role only; general account status stays untouched.
            artistRole.changeAuthorizationState(ACTIVE);
            userRoleRepository.save(artistRole);
            historyAction = "REINSTATE_APPROVED";
            newRoleState = ACTIVE;
        } else if ("REJECT".equals(decision)) {
            String effectiveReason = requireReason(reason, "A rejection reason of at least 5 characters is required.");
            reinstatement.reject(admin.id(), effectiveReason);
            historyAction = "REINSTATE_REJECTED";
            newRoleState = artistRole.getAuthorizationState();
        } else {
            throw new DomainException(
                    HttpStatus.BAD_REQUEST, "INVALID_DECISION",
                    "Decision must be APPROVE or REJECT.");
        }

        ArtistReinstatementRequest saved = reinstatementRepository.save(reinstatement);
        historyRepository.save(new RoleAuthorizationHistoryEntry(
                UUID.randomUUID(),
                saved.getArtistId(),
                ARTIST_ROLE,
                historyAction,
                SUSPENDED,
                newRoleState,
                admin.id(),
                saved.getReviewerNote()
        ));

        auditTrailPort.record(
                admin.id(),
                "ARTIST_REINSTATEMENT_" + saved.getStatus().name(),
                "artist_reinstatement_request",
                saved.getId().toString(),
                ApplicationStatus.PENDING.name(),
                saved.getStatus().name(),
                saved.getReviewerNote()
        );

        eventPublisher.publishEvent(new ArtistReinstatementDecisionEvent(
                saved.getId(),
                saved.getArtistId(),
                admin.id(),
                saved.getStatus(),
                saved.getReviewerNote(),
                saved.getReviewedAt()
        ));

        return ReinstatementRequestResponse.from(saved);
    }

    private String normalizeRole(String raw) {
        String role = raw == null ? "" : raw.trim().toUpperCase(Locale.ROOT);
        if (!MANAGEABLE_ROLES.contains(role)) {
            throw new DomainException(
                    HttpStatus.BAD_REQUEST, "INVALID_ROLE_TYPE",
                    "Role type must be ARTIST, CURATOR, or INSTITUTION_REP.");
        }
        return role;
    }

    private String normalizeAction(String raw) {
        String action = raw == null ? "" : raw.trim().toUpperCase(Locale.ROOT);
        if (!"SUSPEND".equals(action) && !"REVOKE".equals(action) && !"REINSTATE".equals(action)) {
            throw new DomainException(
                    HttpStatus.BAD_REQUEST, "INVALID_ROLE_ACTION",
                    "Action must be SUSPEND, REVOKE, or REINSTATE.");
        }
        return action;
    }

    private String requireReason(String raw, String message) {
        String trimmed = raw == null ? "" : raw.trim();
        if (trimmed.length() < 5) {
            throw new DomainException(HttpStatus.BAD_REQUEST, "REASON_REQUIRED", message);
        }
        return trimmed;
    }

    private List<String> normalizeSupportingUrls(List<String> rawUrls) {
        if (rawUrls == null || rawUrls.isEmpty()) {
            return List.of();
        }
        List<String> cleaned = rawUrls.stream()
                .filter(s -> s != null && !s.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
        for (String url : cleaned) {
            if (url.startsWith("/")) {
                continue;
            }
            try {
                URI uri = URI.create(url);
                String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
                if ((!"http".equals(scheme) && !"https".equals(scheme)) || uri.getHost() == null) {
                    throw new DomainException(
                            HttpStatus.BAD_REQUEST, "INVALID_SUPPORTING_URL",
                            "Supporting URLs must be valid http(s) links or uploaded asset paths.");
                }
            } catch (IllegalArgumentException ex) {
                throw new DomainException(
                        HttpStatus.BAD_REQUEST, "INVALID_SUPPORTING_URL",
                        "Supporting URLs must be valid http(s) links or uploaded asset paths.");
            }
        }
        return cleaned;
    }

    private AuthenticatedUserSummary requireAdmin() {
        AuthenticatedUserSummary user = currentUserPort.requireCurrentUser();
        if (!user.hasRole("ADMIN")) {
            throw new DomainException(
                    HttpStatus.FORBIDDEN, "ADMIN_REQUIRED",
                    "Administrator authorization is required for this operation.");
        }
        return user;
    }
}
