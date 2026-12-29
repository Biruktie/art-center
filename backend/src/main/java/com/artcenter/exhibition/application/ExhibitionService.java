package com.artcenter.exhibition.application;

import com.artcenter.admin.application.AuditTrailPort;
import com.artcenter.common.exception.DomainException;
import com.artcenter.exhibition.api.*;
import com.artcenter.identity.application.AuthenticatedUserSummary;
import com.artcenter.identity.application.CurrentUserPort;
import com.artcenter.identity.application.InstitutionExhibitionAuthorization;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class ExhibitionService {
    private final JdbcTemplate jdbc;
    private final CurrentUserPort users;
    private final InstitutionExhibitionAuthorization institutionAuthorization;
    private final AuditTrailPort audit;

    public ExhibitionService(JdbcTemplate jdbc, CurrentUserPort users,
                             InstitutionExhibitionAuthorization institutionAuthorization,
                             AuditTrailPort audit) {
        this.jdbc = jdbc;
        this.users = users;
        this.institutionAuthorization = institutionAuthorization;
        this.audit = audit;
    }

    @Transactional
    public ExhibitionProposalResponse propose(ExhibitionProposalRequest request) {
        AuthenticatedUserSummary actor = users.requireCurrentUser();
        if (!actor.hasRole("ARTIST")) {
            throw forbidden("Only an authenticated artist can submit an exhibition proposal.");
        }
        UUID id = UUID.randomUUID();
        Instant created = Instant.now();
        jdbc.update("""
                INSERT INTO exhibition_proposals (id, proposer_id, title, description, format, proposed_details)
                VALUES (?, ?, ?, ?, ?, ?)
                """, id, actor.id(), request.title().trim(), request.description().trim(),
                request.format().trim(), request.proposedDetails());
        audit.record(actor.id(), "EXHIBITION_PROPOSED", "exhibition_proposal", id.toString(), null,
                "SUBMITTED", "Artist exhibition proposal submitted; curator review required.");
        return new ExhibitionProposalResponse(id, actor.id(), request.title().trim(),
                request.description().trim(), request.format().trim(), request.proposedDetails(), "SUBMITTED", created);
    }

    @Transactional
    public ExhibitionResponse create(ExhibitionRequest request) {
        AuthenticatedUserSummary actor = users.requireCurrentUser();
        String organizerType = normalize(request.organizerType());
        String visibility = normalize(request.visibility());
        if (!"CURATOR".equals(organizerType) && !"INSTITUTION".equals(organizerType)) {
            throw bad("INVALID_ORGANIZER_TYPE", "Organizer type must be CURATOR or INSTITUTION.");
        }
        if (!"PUBLIC".equals(visibility) && !"UNLISTED".equals(visibility) && !"PRIVATE".equals(visibility)) {
            throw bad("INVALID_EXHIBITION_VISIBILITY", "Visibility must be PUBLIC, UNLISTED, or PRIVATE.");
        }
        if (request.startsAt() != null && request.endsAt() != null && !request.endsAt().isAfter(request.startsAt())) {
            throw bad("INVALID_EXHIBITION_SCHEDULE", "End time must be after start time.");
        }

        UUID organizerId = request.organizerId() == null ? actor.id() : request.organizerId();
        if ("CURATOR".equals(organizerType)) {
            if (!actor.hasRole("CURATOR") || !actor.id().equals(organizerId)) {
                throw forbidden("An active curator can create exhibitions only under their own organizer identity.");
            }
        } else {
            if (request.organizerId() == null) {
                throw bad("INSTITUTION_REQUIRED", "An institution ID is required for an institutional exhibition.");
            }
            organizerId = request.organizerId();
            institutionAuthorization.requireCanOrganizeExhibition(organizerId, actor.id());
        }

        UUID id = UUID.randomUUID();
        String status = "DRAFT";
        jdbc.update("""
                INSERT INTO exhibitions (id, title, description, format, organizer_type, organizer_id,
                    created_by_id, assigned_curator_id, visibility, status, starts_at, ends_at, open_call)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, id, request.title().trim(), request.description().trim(), request.format().trim(),
                organizerType, organizerId, actor.id(), "CURATOR".equals(organizerType) ? actor.id() : null,
                visibility, status, timestamp(request.startsAt()), timestamp(request.endsAt()), request.openCall());
        history(id, actor.id(), "EXHIBITION_CREATED", null, status, "Authorized organizer created exhibition.");
        audit.record(actor.id(), "EXHIBITION_CREATED", "exhibition", id.toString(), null, status,
                "Created by authorized " + organizerType.toLowerCase(Locale.ROOT) + " organizer.");
        return getById(id);
    }

    @Transactional(readOnly = true)
    public ExhibitionResponse get(UUID id) {
        ExhibitionResponse exhibition = getById(id);
        if ("PRIVATE".equals(exhibition.visibility())) {
            AuthenticatedUserSummary actor = users.findCurrentUser().orElse(null);
            boolean allowed = actor != null && (actor.id().equals(exhibition.createdById())
                    || actor.id().equals(exhibition.assignedCuratorId())
                    || ("INSTITUTION".equals(exhibition.organizerType()) && actor.hasRole("INSTITUTION_REP")));
            if (!allowed) throw new DomainException(HttpStatus.NOT_FOUND, "EXHIBITION_NOT_FOUND", "Exhibition was not found.");
        }
        return exhibition;
    }

    private ExhibitionResponse getById(UUID id) {
        return jdbc.query("SELECT * FROM exhibitions WHERE id = ?", (rs, row) -> map(rs), id).stream()
                .findFirst().orElseThrow(() -> new DomainException(HttpStatus.NOT_FOUND,
                        "EXHIBITION_NOT_FOUND", "Exhibition was not found."));
    }

    private void history(UUID exhibitionId, UUID actorId, String action, String previous, String next, String reason) {
        jdbc.update("INSERT INTO exhibition_history (id, exhibition_id, actor_id, action, previous_state, new_state, reason) VALUES (?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), exhibitionId, actorId, action, previous, next, reason);
    }

    private ExhibitionResponse map(ResultSet rs) throws SQLException {
        return new ExhibitionResponse(rs.getObject("id", UUID.class), rs.getString("title"),
                rs.getString("description"), rs.getString("format"), rs.getString("organizer_type"),
                rs.getObject("organizer_id", UUID.class), rs.getObject("created_by_id", UUID.class),
                rs.getObject("assigned_curator_id", UUID.class), rs.getString("visibility"), rs.getString("status"),
                instant(rs.getTimestamp("starts_at")), instant(rs.getTimestamp("ends_at")),
                rs.getBoolean("open_call"), instant(rs.getTimestamp("created_at")), instant(rs.getTimestamp("updated_at")));
    }

    private static Instant instant(Timestamp value) { return value == null ? null : value.toInstant(); }
    private static Timestamp timestamp(Instant value) { return value == null ? null : Timestamp.from(value); }
    private static String normalize(String value) { return value == null ? "" : value.trim().toUpperCase(Locale.ROOT); }
    private static DomainException bad(String code, String message) { return new DomainException(HttpStatus.BAD_REQUEST, code, message); }
    private static DomainException forbidden(String message) { return new DomainException(HttpStatus.FORBIDDEN, "EXHIBITION_FORBIDDEN", message); }
}
