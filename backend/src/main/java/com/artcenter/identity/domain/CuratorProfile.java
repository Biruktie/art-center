package com.artcenter.identity.domain;

import com.artcenter.identity.infrastructure.JsonStringListConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Authorized curator professional profile created only upon admin approval (ART-66, FR-GOV-002).
 */
@Entity
@Table(name = "curator_profiles")
public class CuratorProfile {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "curatorial_bio", nullable = false, columnDefinition = "TEXT")
    private String curatorialBio;

    @Column(name = "affiliated_institution", length = 150)
    private String affiliatedInstitution;

    @Convert(converter = JsonStringListConverter.class)
    @Column(name = "portfolio_urls", nullable = false, columnDefinition = "TEXT")
    private List<String> portfolioUrls = List.of();

    @Column(name = "authorized_by_id", nullable = false)
    private UUID authorizedById;

    @Column(name = "authorized_at", nullable = false, updatable = false)
    private Instant authorizedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected CuratorProfile() {
    }

    public CuratorProfile(
            UUID userId,
            String curatorialBio,
            String affiliatedInstitution,
            List<String> portfolioUrls,
            UUID authorizedById
    ) {
        this.userId = userId;
        this.curatorialBio = curatorialBio;
        this.affiliatedInstitution = affiliatedInstitution;
        this.portfolioUrls = portfolioUrls == null ? List.of() : List.copyOf(portfolioUrls);
        this.authorizedById = authorizedById;
    }

    public void updateFromApproval(
            String curatorialBio,
            String affiliatedInstitution,
            List<String> portfolioUrls,
            UUID authorizedById
    ) {
        this.curatorialBio = curatorialBio;
        this.affiliatedInstitution = affiliatedInstitution;
        this.portfolioUrls = portfolioUrls == null ? List.of() : List.copyOf(portfolioUrls);
        this.authorizedById = authorizedById;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.authorizedAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getUserId() {
        return userId;
    }

    public String getCuratorialBio() {
        return curatorialBio;
    }

    public String getAffiliatedInstitution() {
        return affiliatedInstitution;
    }

    public List<String> getPortfolioUrls() {
        return portfolioUrls;
    }

    public UUID getAuthorizedById() {
        return authorizedById;
    }

    public Instant getAuthorizedAt() {
        return authorizedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
