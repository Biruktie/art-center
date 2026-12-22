
package com.artcenter.trust.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Represents a user-submitted report against a platform resource or behavior.
 */
@Entity
@Table(name = "reports")
public class Report {

    private static final int MAX_EXPLANATION_LENGTH = 2000;

    @Id
    private UUID id;

    @Column(name = "reporter_id", nullable = false)
    private UUID reporterId;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 40)
    private ReportTargetType targetType;

    @Column(name = "target_id", nullable = false)
    private UUID targetId;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private ReportCategory category;

    @Column(name = "explanation", nullable = false, columnDefinition = "TEXT")
    private String explanation;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ReportStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Report() {
    }

    public Report(
            UUID reporterId,
            ReportTargetType targetType,
            UUID targetId,
            ReportCategory category,
            String explanation
    ) {
        if (reporterId == null) {
            throw new IllegalArgumentException("Reporter ID is required.");
        }

        if (targetType == null) {
            throw new IllegalArgumentException("Report target type is required.");
        }

        if (targetId == null) {
            throw new IllegalArgumentException("Report target ID is required.");
        }

        if (category == null) {
            throw new IllegalArgumentException("Report category is required.");
        }

        if (explanation == null || explanation.isBlank()) {
            throw new IllegalArgumentException("Report explanation cannot be empty.");
        }

        String normalizedExplanation = explanation.trim();

        if (normalizedExplanation.length() > MAX_EXPLANATION_LENGTH) {
            throw new IllegalArgumentException(
                    "Report explanation cannot exceed "
                            + MAX_EXPLANATION_LENGTH + " characters."
            );
        }

        this.id = UUID.randomUUID();
        this.reporterId = reporterId;
        this.targetType = targetType;
        this.targetId = targetId;
        this.category = category;
        this.explanation = normalizedExplanation;
        this.status = ReportStatus.PENDING;
    }

    /**
     * Moves a pending report into moderator review.
     */
    public void markUnderReview() {
        if (status != ReportStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending reports can be moved into review."
            );
        }

        this.status = ReportStatus.UNDER_REVIEW;
    }

    /**
     * Marks a report as resolved.
     */
    public void resolve() {
        if (status != ReportStatus.UNDER_REVIEW) {
            throw new IllegalStateException(
                    "Only reports under review can be resolved."
            );
        }

        this.status = ReportStatus.RESOLVED;
    }

    /**
     * Dismisses a report.
     */
    public void dismiss() {
        if (status != ReportStatus.UNDER_REVIEW) {
            throw new IllegalStateException(
                    "Only reports under review can be dismissed."
            );
        }

        this.status = ReportStatus.DISMISSED;
    }

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }

        Instant now = Instant.now();

        if (createdAt == null) {
            createdAt = now;
        }

        if (updatedAt == null) {
            updatedAt = now;
        }

        if (status == null) {
            status = ReportStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getReporterId() {
        return reporterId;
    }

    public ReportTargetType getTargetType() {
        return targetType;
    }

    public UUID getTargetId() {
        return targetId;
    }

    public ReportCategory getCategory() {
        return category;
    }

    public String getExplanation() {
        return explanation;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
