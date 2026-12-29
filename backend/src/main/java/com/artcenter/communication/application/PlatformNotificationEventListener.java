package com.artcenter.communication.application;

import com.artcenter.communication.domain.NotificationCategory;
import com.artcenter.identity.application.ArtistApplicationDecisionEvent;
import com.artcenter.identity.application.ArtistApplicationSubmittedEvent;
import com.artcenter.identity.application.ArtistReinstatementDecisionEvent;
import com.artcenter.identity.application.ArtistReinstatementSubmittedEvent;
import com.artcenter.identity.application.CuratorApplicationDecisionEvent;
import com.artcenter.identity.application.CuratorApplicationSubmittedEvent;
import com.artcenter.identity.application.InstitutionVerificationDecisionEvent;
import com.artcenter.identity.application.RoleAuthorizationChangedEvent;
import com.artcenter.identity.domain.ApplicationStatus;
import com.artcenter.identity.application.ArtistInvitationAcceptedEvent;
import com.artcenter.identity.application.ArtistInvitationIssuedEvent;
import com.artcenter.identity.application.UserLookupPort;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Objects;

/**
 * Listens for domain events across ArtCenter subsystems and safely delegates
 * notification creation so failures never abort originating operations (ART-92, FR-NOT-001).
 */
@Component
public class PlatformNotificationEventListener {

    private static final Logger log = LoggerFactory.getLogger(PlatformNotificationEventListener.class);

    private final NotificationGenerationPort notificationGenerationPort;
    private final UserLookupPort userLookupPort;

    private final NotificationFailureTrackingService failureTrackingService;

    public PlatformNotificationEventListener(
            NotificationGenerationPort notificationGenerationPort,
            UserLookupPort userLookupPort,
            NotificationFailureTrackingService failureTrackingService

    ) {
        this.notificationGenerationPort = notificationGenerationPort;
        this.userLookupPort = userLookupPort;
        this.failureTrackingService = failureTrackingService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onPlatformNotification(PlatformNotificationEvent event) {
        if (event == null) {
            return;
        }
        safelyGenerate(new GenerateNotificationCommand(
                event.recipientId(),
                event.category(),
                event.title(),
                event.body(),
                event.sourceEventType(),
                event.sourceEventId()
        ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onMessageCreated(MessageCreatedEvent event) {
        if (event == null || event.messageId() == null || event.recipientIds() == null) {
            return;
        }
        event.recipientIds().stream()
                .filter(Objects::nonNull)
                .filter(recipientId -> !recipientId.equals(event.senderId()))
                .distinct()
                .forEach(recipientId -> safelyGenerate(new GenerateNotificationCommand(
                        recipientId,
                        NotificationCategory.MESSAGES,
                        "New direct message",
                        "You received a new direct message in your ArtCenter inbox.",
                        "MESSAGE_CREATED",
                        event.messageId().toString()
                )));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onArtistApplicationSubmitted(ArtistApplicationSubmittedEvent event) {
        if (event == null || event.applicationId() == null || event.applicantId() == null) {
            return;
        }
        safelyGenerate(new GenerateNotificationCommand(
                event.applicantId(),
                NotificationCategory.SECURITY,
                "Artist application submitted",
                "Your artist authorization application is now pending review.",
                "ARTIST_APPLICATION_SUBMITTED",
                event.applicationId().toString()
        ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onArtistApplicationDecision(ArtistApplicationDecisionEvent event) {
        if (event == null || event.applicationId() == null || event.applicantId() == null || event.decision() == null) {
            return;
        }
        boolean approved = event.decision() == ApplicationStatus.APPROVED;
        String title = approved ? "Artist application approved" : "Artist application rejected";
        String body = approved
                ? "Congratulations! Your artist authorization has been approved."
                : "Your artist application was rejected: "
                        + (event.note() == null ? "See reviewer feedback in your dashboard." : event.note());
        String eventId = event.applicationId() + ":" + (event.reviewedAt() == null ? event.decision().name() : event.reviewedAt().toEpochMilli());
        safelyGenerate(new GenerateNotificationCommand(
                event.applicantId(),
                NotificationCategory.SECURITY,
                title,
                body,
                "ARTIST_APPLICATION_" + event.decision().name(),
                eventId
        ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onCuratorApplicationSubmitted(CuratorApplicationSubmittedEvent event) {
        if (event == null || event.applicationId() == null || event.applicantId() == null) {
            return;
        }
        safelyGenerate(new GenerateNotificationCommand(
                event.applicantId(),
                NotificationCategory.SECURITY,
                "Curator application submitted",
                "Your curator authorization application is now queued for administrative review.",
                "CURATOR_APPLICATION_SUBMITTED",
                event.applicationId().toString()
        ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onCuratorApplicationDecision(CuratorApplicationDecisionEvent event) {
        if (event == null || event.applicationId() == null || event.applicantId() == null || event.decision() == null) {
            return;
        }
        boolean approved = event.decision() == ApplicationStatus.APPROVED;
        String title = approved ? "Curator application approved" : "Curator application rejected";
        String body = approved
                ? "Congratulations! Your curator authorization and profile are now active."
                : "Your curator application was rejected: "
                        + (event.note() == null ? "See reviewer feedback in your dashboard." : event.note());
        String eventId = event.applicationId() + ":"
                + (event.reviewedAt() == null ? event.decision().name() : event.reviewedAt().toEpochMilli());
        safelyGenerate(new GenerateNotificationCommand(
                event.applicantId(),
                NotificationCategory.SECURITY,
                title,
                body,
                "CURATOR_APPLICATION_" + event.decision().name(),
                eventId
        ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onInstitutionVerificationDecision(InstitutionVerificationDecisionEvent event) {
        if (event == null || event.institutionId() == null || event.recipientIds() == null || event.decision() == null) {
            return;
        }
        boolean approved = "APPROVED".equalsIgnoreCase(event.decision());
        String title = approved ? "Institution verified" : "Institution verification rejected";
        String body = approved
                ? event.institutionName() + " has been verified on ArtCenter."
                : "Verification for " + event.institutionName() + " was rejected: "
                        + (event.reason() == null ? "Please review feedback and resubmit." : event.reason());
        String baseEventId = event.institutionId() + ":"
                + (event.reviewedAt() == null ? event.decision() : event.reviewedAt().toEpochMilli());
        event.recipientIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .forEach(recipientId -> safelyGenerate(new GenerateNotificationCommand(
                        recipientId,
                        NotificationCategory.SECURITY,
                        title,
                        body,
                        "INSTITUTION_VERIFICATION_" + event.decision().toUpperCase(),
                        baseEventId
                )));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onRoleAuthorizationChanged(RoleAuthorizationChangedEvent event) {
        if (event == null || event.userId() == null || event.roleType() == null || event.action() == null) {
            return;
        }
        String label = event.roleType().toLowerCase().replace('_', ' ');
        String title = switch (event.action()) {
            case "SUSPEND" -> "Role authorization suspended";
            case "REVOKE" -> "Role authorization revoked";
            case "REINSTATE" -> "Role authorization reinstated";
            default -> "Role authorization updated";
        };
        String body = "Your " + label + " authorization is now " + event.newState()
                + ". Reason: " + (event.reason() == null ? "Administrative decision." : event.reason());
        String eventId = event.userId() + ":" + event.roleType() + ":"
                + (event.occurredAt() == null ? event.action() : event.occurredAt().toEpochMilli());
        safelyGenerate(new GenerateNotificationCommand(
                event.userId(),
                NotificationCategory.SECURITY,
                title,
                body,
                "ROLE_AUTHORIZATION_" + event.action(),
                eventId
        ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onArtistReinstatementSubmitted(ArtistReinstatementSubmittedEvent event) {
        if (event == null || event.requestId() == null || event.artistId() == null) {
            return;
        }
        safelyGenerate(new GenerateNotificationCommand(
                event.artistId(),
                NotificationCategory.SECURITY,
                "Artist reinstatement requested",
                "Your artist reinstatement request is now pending administrative review.",
                "ARTIST_REINSTATEMENT_SUBMITTED",
                event.requestId().toString()
        ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onArtistReinstatementDecision(ArtistReinstatementDecisionEvent event) {
        if (event == null || event.requestId() == null || event.artistId() == null || event.decision() == null) {
            return;
        }
        boolean approved = event.decision() == ApplicationStatus.APPROVED;
        String title = approved ? "Artist reinstatement approved" : "Artist reinstatement rejected";
        String body = approved
                ? "Your artist authorization has been restored to ACTIVE."
                : "Your artist reinstatement request was rejected: "
                        + (event.reason() == null ? "See reviewer feedback in your dashboard." : event.reason());
        String eventId = event.requestId() + ":"
                + (event.reviewedAt() == null ? event.decision().name() : event.reviewedAt().toEpochMilli());
        safelyGenerate(new GenerateNotificationCommand(
                event.artistId(),
                NotificationCategory.SECURITY,
                title,
                body,
                "ARTIST_REINSTATEMENT_" + event.decision().name(),
                eventId
        ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onArtistInvitationAccepted(ArtistInvitationAcceptedEvent event) {
        if (event == null || event.invitationId() == null || event.acceptedByUserId() == null) {
            return;
        }
        safelyGenerate(new GenerateNotificationCommand(
                event.acceptedByUserId(),
                NotificationCategory.SECURITY,
                "Artist invitation accepted",
                "Your artist onboarding invitation has been linked to your account.",
                "ARTIST_INVITATION_ACCEPTED",
                event.invitationId().toString()
        ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onArtistInvitationIssued(ArtistInvitationIssuedEvent event) {
        if (event == null || event.invitationId() == null || event.inviteeEmail() == null) {
            return;
        }
        try {
            userLookupPort.findUserIdByEmail(event.inviteeEmail())
                    .ifPresent(recipientId -> safelyGenerate(new GenerateNotificationCommand(
                            recipientId,
                            NotificationCategory.SECURITY,
                            "Artist onboarding invitation received",
                            "You have received an artist onboarding invitation on ArtCenter.",
                            "ARTIST_INVITATION_ISSUED",
                            event.invitationId().toString()
                    )));
        } catch (RuntimeException ex) {
            log.error(
                    "Notification recipient resolution failed: eventType=ARTIST_INVITATION_ISSUED, exceptionType={}",
                    ex.getClass().getSimpleName()
            );

            try {
                failureTrackingService.record("ARTIST_INVITATION_ISSUED", ex);
            } catch (RuntimeException trackingException) {
                log.error(
                        "Could not persist notification failure: eventType=ARTIST_INVITATION_ISSUED, exceptionType={}",
                        trackingException.getClass().getSimpleName()
                );
            }
        }
    }

    private void safelyGenerate(GenerateNotificationCommand command) {
        try {
            notificationGenerationPort.generate(command);
        } catch (RuntimeException ex) {
            log.error(
                    "Notification generation failed: eventType={}, exceptionType={}",
                    command.sourceEventType(),
                    ex.getClass().getSimpleName()
            );

            try {
                failureTrackingService.record(command.sourceEventType(), ex);
            } catch (RuntimeException trackingException) {
                log.error(
                        "Could not persist notification failure: eventType={}, exceptionType={}",
                        command.sourceEventType(),
                        trackingException.getClass().getSimpleName()
                );
            }
        }
    }
}
