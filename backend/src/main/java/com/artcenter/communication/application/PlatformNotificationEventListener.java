package com.artcenter.communication.application;

import com.artcenter.communication.domain.NotificationCategory;
import com.artcenter.identity.application.ArtistApplicationSubmittedEvent;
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
