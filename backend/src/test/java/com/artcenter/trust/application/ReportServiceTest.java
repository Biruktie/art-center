
package com.artcenter.trust.application;

import com.artcenter.admin.application.AuditTrailPort;
import com.artcenter.common.exception.DomainException;
import com.artcenter.communication.infrastructure.MessageRepository;
import com.artcenter.identity.application.AuthenticatedUserSummary;
import com.artcenter.identity.application.CurrentUserPort;
import com.artcenter.trust.domain.Report;
import com.artcenter.trust.domain.ReportCategory;
import com.artcenter.trust.domain.ReportStatus;
import com.artcenter.communication.domain.Message;
import com.artcenter.trust.domain.ReportTargetType;
import com.artcenter.trust.infrastructure.ReportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.Assert.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private ReportTargetValidator reportTargetValidator;

    @Mock
    private CurrentUserPort currentUserPort;

    @Mock
    private AuditTrailPort auditTrailPort;

    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private ReportService reportService;

    private UUID reporterId;
    private UUID targetId;

    @BeforeEach
    void setUp() {
        reporterId = UUID.randomUUID();
        targetId = UUID.randomUUID();
    }

    private AuthenticatedUserSummary userWithRole(String role) {
        return new AuthenticatedUserSummary(
                reporterId,
                "user@example.com",
                true,
                true,
                "ACTIVE",
                Set.of(role)
        );
    }

    private Report createReport() {
        return new Report(
                reporterId,
                ReportTargetType.ARTWORK,
                targetId,
                ReportCategory.SPAM,
                "This artwork listing appears suspicious."
        );
    }

    @Test
    void submitReportShouldSavePendingReportForAuthenticatedUser() {
        when(reportRepository.save(any(Report.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(currentUserPort.requireCurrentUser()).thenReturn(userWithRole("USER"));
        when(reportTargetValidator.exists(ReportTargetType.ARTWORK, targetId))
                .thenReturn(true);

        Report result = reportService.submitReport(
                ReportTargetType.ARTWORK,
                targetId,
                ReportCategory.SPAM,
                "Suspicious artwork listing."
        );

        assertThat(result.getReporterId()).isEqualTo(reporterId);
        assertThat(result.getStatus()).isEqualTo(ReportStatus.PENDING);
        verify(reportRepository).save(any(Report.class));
    }

    @Test
    void getMyReportsShouldReturnOnlyCurrentUsersReports() {
        Report ownReport = createReport();

        when(currentUserPort.requireCurrentUser()).thenReturn(userWithRole("USER"));
        when(reportRepository.findAllByReporterIdOrderByCreatedAtDesc(reporterId))
                .thenReturn(List.of(ownReport));

        List<Report> result = reportService.getMyReports();

        assertThat(result).containsExactly(ownReport);
        verify(reportRepository)
                .findAllByReporterIdOrderByCreatedAtDesc(reporterId);
        verify(reportRepository, never()).findAll();
    }

    @Test
    void nonAdminShouldNotAccessModerationQueue() {
        when(currentUserPort.requireCurrentUser()).thenReturn(userWithRole("USER"));

        assertThatThrownBy(() -> reportService.getModerationQueue(null))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("not authorized");

        verifyNoInteractions(reportRepository);
    }

    @Test
    void nonAdminShouldNotChangeReportStatus() {
        when(currentUserPort.requireCurrentUser()).thenReturn(userWithRole("CURATOR"));

        assertThatThrownBy(() ->
                reportService.markUnderReview(UUID.randomUUID(), "Review requested.")
        ).isInstanceOf(DomainException.class);

        verifyNoInteractions(reportRepository, auditTrailPort);
    }

    @Test
    void adminShouldMovePendingReportToReviewAndRecordAudit() {
        Report report = createReport();
        UUID reportId = report.getId();

        when(currentUserPort.requireCurrentUser()).thenReturn(userWithRole("ADMIN"));
        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        when(reportRepository.save(any(Report.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Report result = reportService.markUnderReview(
                reportId,
                "Moderator started investigating."
        );

        assertThat(result.getStatus()).isEqualTo(ReportStatus.UNDER_REVIEW);
        verify(reportRepository).save(report);
        verify(auditTrailPort).record(
                reporterId,
                "REPORT_MARKED_UNDER_REVIEW",
                "REPORT",
                reportId.toString(),
                "PENDING",
                "UNDER_REVIEW",
                "Moderator started investigating."
        );
    }

    @Test
    void adminShouldResolveReportAndRecordAudit() {
        Report report = createReport();
        report.markUnderReview();
        UUID reportId = report.getId();

        when(currentUserPort.requireCurrentUser()).thenReturn(userWithRole("ADMIN"));
        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        when(reportRepository.save(any(Report.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Report result = reportService.resolveReport(
                reportId,
                "Investigation confirmed the reported issue."
        );

        assertThat(result.getStatus()).isEqualTo(ReportStatus.RESOLVED);
        verify(reportRepository).save(report);
        verify(auditTrailPort).record(
                reporterId,
                "REPORT_RESOLVED",
                "REPORT",
                reportId.toString(),
                "UNDER_REVIEW",
                "RESOLVED",
                "Investigation confirmed the reported issue."
        );
    }

    @Test
    void adminShouldDismissReportAndRecordAudit() {
        Report report = createReport();
        report.markUnderReview();
        UUID reportId = report.getId();

        when(currentUserPort.requireCurrentUser()).thenReturn(userWithRole("ADMIN"));
        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        when(reportRepository.save(any(Report.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Report result = reportService.dismissReport(
                reportId,
                "Investigation found insufficient evidence."
        );

        assertThat(result.getStatus()).isEqualTo(ReportStatus.DISMISSED);
        verify(reportRepository).save(report);
        verify(auditTrailPort).record(
                reporterId,
                "REPORT_DISMISSED",
                "REPORT",
                reportId.toString(),
                "UNDER_REVIEW",
                "DISMISSED",
                "Investigation found insufficient evidence."
        );
    }

    @Test
    void adminShouldNotResolvePendingReportDirectly() {
        Report report = createReport();
        UUID reportId = report.getId();

        when(currentUserPort.requireCurrentUser()).thenReturn(userWithRole("ADMIN"));
        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        assertThatThrownBy(() ->
                reportService.resolveReport(reportId, "Attempted direct resolution.")
        ).isInstanceOf(DomainException.class);

        assertThat(report.getStatus()).isEqualTo(ReportStatus.PENDING);
        verify(reportRepository, never()).save(any());
        verifyNoInteractions(auditTrailPort);
    }

    @Test
    void adminShouldNotStartReviewTwice() {
        Report report = createReport();
        report.markUnderReview();
        UUID reportId = report.getId();

        when(currentUserPort.requireCurrentUser()).thenReturn(userWithRole("ADMIN"));
        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        assertThatThrownBy(() ->
                reportService.markUnderReview(reportId, "Duplicate review attempt.")
        ).isInstanceOf(DomainException.class);

        assertThat(report.getStatus()).isEqualTo(ReportStatus.UNDER_REVIEW);
        verify(reportRepository, never()).save(any());
        verifyNoInteractions(auditTrailPort);
    }

    @Test
    void moderationShouldRejectBlankReason() {
        when(currentUserPort.requireCurrentUser()).thenReturn(userWithRole("ADMIN"));

        assertThatThrownBy(() ->
                reportService.markUnderReview(UUID.randomUUID(), " ")
        ).isInstanceOf(DomainException.class);

        verifyNoInteractions(reportRepository, auditTrailPort);
    }

    @Test
    void adminShouldRetrieveMessageEvidence() {
        Report report = new Report(
                reporterId,
                ReportTargetType.MESSAGE,
                targetId,
                ReportCategory.HARASSMENT,
                "Inappropriate message"
        );

        Message message = mock(Message.class);

        when(currentUserPort.requireCurrentUser())
                .thenReturn(userWithRole("ADMIN"));
        when(reportRepository.findById(report.getId()))
                .thenReturn(Optional.of(report));
        when(messageRepository.findById(targetId))
                .thenReturn(Optional.of(message));

        assertSame(
                message,
                reportService.getMessageEvidenceForModeration(report.getId())
        );

        verify(messageRepository).findById(targetId);
        }

    @Test
    void nonAdminShouldNotRetrieveMessageEvidence() {
        when(currentUserPort.requireCurrentUser())
                .thenReturn(userWithRole("USER"));

        assertThrows(
                DomainException.class,
                () -> reportService.getMessageEvidenceForModeration(UUID.randomUUID())
        );

        verifyNoInteractions(messageRepository);
        }

    @Test
    void shouldRejectMessageEvidenceForNonMessageReport() {
        Report report = createReport();

        when(currentUserPort.requireCurrentUser())
                .thenReturn(userWithRole("ADMIN"));
        when(reportRepository.findById(report.getId()))
                .thenReturn(Optional.of(report));

        assertThrows(
                DomainException.class,
                () -> reportService.getMessageEvidenceForModeration(report.getId())
        );

        verifyNoInteractions(messageRepository);
        }

    @Test
    void shouldRejectMissingReportedMessage() {
        Report report = new Report(
                reporterId,
                ReportTargetType.MESSAGE,
                targetId,
                ReportCategory.HARASSMENT,
                "Inappropriate message"
        );

        when(currentUserPort.requireCurrentUser())
                .thenReturn(userWithRole("ADMIN"));
        when(reportRepository.findById(report.getId()))
                .thenReturn(Optional.of(report));
        when(messageRepository.findById(targetId))
                .thenReturn(Optional.empty());

        assertThrows(
                DomainException.class,
                () -> reportService.getMessageEvidenceForModeration(report.getId())
        );
        }
}
