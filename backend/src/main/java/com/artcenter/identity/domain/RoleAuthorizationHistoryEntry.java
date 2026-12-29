package com.artcenter.identity.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Immutable audit record for professional role authorization transitions (ART-31, ART-32).
 */
@Entity
@Table(name = "role_authorization_history")
public class RoleAuthorizationHistoryEntry {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "role_type", nullable = false, length = 32)
    private String roleType;

    @Column(nullable = false, length = 32)
    private String action;

    @Column(name = "previous_state", length = 32)
    private String previousState;

    @Column(name = "new_state", nullable = false, length = 32)
    private String newState;

    @Column(name = "actor_id", nullable = false)
    private UUID actorId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected RoleAuthorizationHistoryEntry() {
    }

    public RoleAuthorizationHistoryEntry(
            UUID id,
            UUID userId,
            String roleType,
            String action,
            String previousState,
            String newState,
            UUID actorId,
            String reason
    ) {
        this.id = id;
        this.userId = userId;
        this.roleType = roleType;
        this.action = action;
        this.previousState = previousState;
        this.newState = newState;
        this.actorId = actorId;
        this.reason = reason;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getRoleType() {
        return roleType;
    }

    public String getAction() {
        return action;
    }

    public String getPreviousState() {
        return previousState;
    }

    public String getNewState() {
        return newState;
    }

    public UUID getActorId() {
        return actorId;
    }

    public String getReason() {
        return reason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
