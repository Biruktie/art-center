package com.artcenter.trust.application;

import com.artcenter.admin.application.AuditTrailPort;
import com.artcenter.common.exception.DomainException;
import com.artcenter.identity.application.AuthenticatedUserSummary;
import com.artcenter.identity.application.CurrentUserPort;
import com.artcenter.trust.domain.Report;
import com.artcenter.trust.domain.ReportCategory;
import com.artcenter.trust.domain.ReportStatus;
import com.artcenter.trust.domain.ReportTargetType;
import com.artcenter.communication.domain.Message;
import com.artcenter.communication.infrastructure.MessageRepository;
import com.artcenter.trust.infrastructure.ReportRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ReportService {

    private static final int MAX_EXPLANATION_LENGTH = 2000;

    private final ReportRepository reportRepository;
    private final ReportTargetValidator reportTargetValidator;
    private final CurrentUserPort currentUserPort;
    private final AuditTrailPort auditTrailPort;
    private final MessageRepository messageRepository;

    public ReportService(
            ReportRepository reportRepository,
            ReportTargetValidator reportTargetValidator,
            CurrentUserPort currentUserPort,
            AuditTrailPort auditTrailPort,
            MessageRepository messageRepository

    ) {
        this.reportRepository = reportRepository;
        this.reportTargetValidator = reportTargetValidator;
        this.currentUserPort = currentUserPort;
        this.auditTrailPort = auditTrailPort;
        this.messageRepository = messageRepository;
    }

    @Transactional
    public Report submitReport(
            ReportTargetType targetType,
            UUID targetId,
            ReportCategory category,
            String explanation
    ) {
        validateInput(targetType, targetId, category, explanation);

        AuthenticatedUserSummary reporter = currentUserPort.requireCurrentUser();

        if (!reportTargetValidator.exists(targetType, targetId)) {
            throw new DomainException(
                    HttpStatus.NOT_FOUND,
                    "REPORT_TARGET_NOT_FOUND",
                    "The reported target does not exist or cannot currently be verified."
            );
        }

        Report report = new Report(
                reporter.id(),
                targetType,
                targetId,
                category,
                explanation
        );

        return reportRepository.save(report);
    }

    @Transactional(readOnly = true)
    public List<Report> getMyReports() {
        AuthenticatedUserSummary user = currentUserPort.requireCurrentUser();

        return reportRepository.findAllByReporterIdOrderByCreatedAtDesc(user.id());
    }

    @Transactional(readOnly = true)
    public List<Report> getModerationQueue(ReportStatus status) {
        requireModerator();

        if (status == null) {
            return reportRepository.findAllByStatusOrderByCreatedAtAsc(
                    ReportStatus.PENDING
            );
        }

        return reportRepository.findAllByStatusOrderByCreatedAtAsc(status);
    }

    @Transactional(readOnly = true)
    public Report getReportForModeration(UUID reportId) {
        requireModerator();
        return findReport(reportId);
    }

    @Transactional
    public Report markUnderReview(UUID reportId, String reason) {
        return changeStatus(
                reportId,
                reason,
                ReportStatus.PENDING,
                ReportStatus.UNDER_REVIEW,
                Report::markUnderReview,
                "REPORT_MARKED_UNDER_REVIEW"
        );
    }

    @Transactional
    public Report resolveReport(UUID reportId, String reason) {
        return changeStatus(
                reportId,
                reason,
                ReportStatus.UNDER_REVIEW,
                ReportStatus.RESOLVED,
                Report::resolve,
                "REPORT_RESOLVED"
        );
    }

    @Transactional
    public Report dismissReport(UUID reportId, String reason) {
        return changeStatus(
                reportId,
                reason,
                ReportStatus.UNDER_REVIEW,
                ReportStatus.DISMISSED,
                Report::dismiss,
                "REPORT_DISMISSED"
        );
    }

    private Report changeStatus(
            UUID reportId,
            String reason,
            ReportStatus expectedStatus,
            ReportStatus newStatus,
            java.util.function.Consumer<Report> transition,
            String action
    ) {
        AuthenticatedUserSummary moderator = requireModerator();
        validateModerationReason(reason);

        Report report = findReport(reportId);

        if (report.getStatus() != expectedStatus) {
            throw new DomainException(
                    HttpStatus.CONFLICT,
                    "INVALID_REPORT_STATUS_TRANSITION",
                    "The report is not in the status required for this action."
            );
        }

        try {
            transition.accept(report);
        } catch (IllegalStateException exception) {
            throw new DomainException(
                    HttpStatus.CONFLICT,
                    "INVALID_REPORT_STATUS_TRANSITION",
                    "The requested report status transition is not allowed."
            );
        }

        auditTrailPort.record(
                moderator.id(),
                action,
                "REPORT",
                report.getId().toString(),
                expectedStatus.name(),
                newStatus.name(),
                reason.trim()
        );

        return reportRepository.save(report);
    }

    @Transactional(readOnly = true)
    public Message getMessageEvidenceForModeration(UUID reportId) {
        requireModerator();

        Report report = findReport(reportId);

        if (report.getTargetType() != ReportTargetType.MESSAGE) {
            throw new DomainException(
                    HttpStatus.BAD_REQUEST,
                    "REPORT_TARGET_IS_NOT_MESSAGE",
                    "The requested report does not target a message."
            );
        }

        return messageRepository.findById(report.getTargetId())
                .orElseThrow(() -> new DomainException(
                        HttpStatus.NOT_FOUND,
                        "REPORTED_MESSAGE_NOT_FOUND",
                        "The reported message could not be found."
                ));
    }

    private Report findReport(UUID reportId) {
        if (reportId == null) {
            throw new DomainException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_REPORT_ID",
                    "A valid report ID is required."
            );
        }

        return reportRepository.findById(reportId)
                .orElseThrow(() -> new DomainException(
                        HttpStatus.NOT_FOUND,
                        "REPORT_NOT_FOUND",
                        "The requested report was not found."
                ));
    }

    private AuthenticatedUserSummary requireModerator() {
        AuthenticatedUserSummary user = currentUserPort.requireCurrentUser();

        if (!user.hasRole("ADMIN")) {
            throw new DomainException(
                    HttpStatus.FORBIDDEN,
                    "REPORT_MODERATION_FORBIDDEN",
                    "You are not authorized to moderate reports."
            );
        }

        return user;
    }

    private void validateModerationReason(String reason) {
        if (reason == null || reason.isBlank() || reason.trim().length() > 1000) {
            throw new DomainException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_MODERATION_REASON",
                    "A moderation reason between 1 and 1000 characters is required."
            );
        }
    }

    private void validateInput(
            ReportTargetType targetType,
            UUID targetId,
            ReportCategory category,
            String explanation
    ) {
        if (targetType == null || targetId == null || category == null) {
            throw new DomainException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_REPORT",
                    "Report target type, target ID, and category are required."
            );
        }

        if (explanation == null || explanation.isBlank()) {
            throw new DomainException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_REPORT_EXPLANATION",
                    "Report explanation cannot be empty."
            );
        }

        if (explanation.trim().length() > MAX_EXPLANATION_LENGTH) {
            throw new DomainException(
                    HttpStatus.BAD_REQUEST,
                    "REPORT_EXPLANATION_TOO_LONG",
                    "Report explanation cannot exceed 2000 characters."
            );
        }
    }
}