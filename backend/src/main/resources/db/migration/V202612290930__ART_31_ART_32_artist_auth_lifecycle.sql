CREATE TABLE role_authorization_history (
    id              UUID PRIMARY KEY,
    user_id         UUID         NOT NULL REFERENCES user_accounts(id),
    role_type       VARCHAR(32)  NOT NULL,
    action          VARCHAR(32)  NOT NULL,
    previous_state  VARCHAR(32),
    new_state       VARCHAR(32)  NOT NULL,
    actor_id        UUID         NOT NULL REFERENCES user_accounts(id),
    reason          TEXT         NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_role_auth_history_action
        CHECK (action IN ('SUSPEND', 'REVOKE', 'REINSTATE', 'REINSTATE_APPROVED', 'REINSTATE_REJECTED'))
);

CREATE INDEX idx_role_auth_history_user_role
    ON role_authorization_history (user_id, role_type, created_at DESC);

CREATE TABLE artist_reinstatement_requests (
    id               UUID PRIMARY KEY,
    artist_id        UUID         NOT NULL REFERENCES user_accounts(id),
    explanation      TEXT         NOT NULL,
    supporting_urls  TEXT         NOT NULL DEFAULT '[]',
    status           VARCHAR(32)  NOT NULL DEFAULT 'PENDING',
    reviewer_id      UUID         REFERENCES user_accounts(id),
    reviewer_note    TEXT,
    submitted_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    reviewed_at      TIMESTAMPTZ,
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_artist_reinstatement_status
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
);

CREATE UNIQUE INDEX uq_artist_reinstatement_pending
    ON artist_reinstatement_requests (artist_id)
    WHERE status = 'PENDING';

CREATE INDEX idx_artist_reinstatement_status
    ON artist_reinstatement_requests (status, submitted_at DESC);
