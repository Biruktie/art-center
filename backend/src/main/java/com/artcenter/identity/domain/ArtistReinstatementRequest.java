package com.artcenter.identity.domain;

import com.artcenter.identity.infrastructure.JsonStringListConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Reinstatement request submitted by a suspended artist for admin review (ART-32, FR-ART-007).
 */
@Entity
@Table(name = "artist_reinstatement_requests")
public class ArtistReinstatementRequest {

    @Id
    private UUID id;

    @Column(name = "artist_id", nullable = false)
    private UUID artistId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String explanation;

    @Convert(converter = JsonStringListConverter.class)
    @Column(name = "supporting_urls", nullable = false, columnDefinition = "TEXT")
    private List<String> supportingUrls = List.of();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    @Column(name = "reviewer_id")
    private UUID reviewerId;

    @Column(name = "reviewer_note", columnDefinition = "TEXT")
    private String reviewerNote;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ArtistReinstatementRequest() {
    }

    public ArtistReinstatementRequest(
            UUID id,
            UUID artistId,
            String explanation,
            List<String> supportingUrls
    ) {
        this.id = id;
        this.artistId = artistId;
        this.explanation = explanation;
        this.supportingUrls = supportingUrls == null ? List.of() : List.copyOf(supportingUrls);
        this.status = ApplicationStatus.PENDING;
    }

    public void approve(UUID reviewerId, String note) {
        this.status = ApplicationStatus.APPROVED;
        this.reviewerId = reviewerId;
        this.reviewerNote = note;
        this.reviewedAt = Instant.now();
    }

    public void reject(UUID reviewerId, String note) {
        this.status = ApplicationStatus.REJECTED;
        this.reviewerId = reviewerId;
        this.reviewerNote = note;
        this.reviewedAt = Instant.now();
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.submittedAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getArtistId() {
        return artistId;
    }

    public String getExplanation() {
        return explanation;
    }

    public List<String> getSupportingUrls() {
        return supportingUrls;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public UUID getReviewerId() {
        return reviewerId;
    }

    public String getReviewerNote() {
        return reviewerNote;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }
}
