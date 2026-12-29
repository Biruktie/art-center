CREATE TABLE curator_profiles (
    user_id                UUID         PRIMARY KEY REFERENCES users(id),
    curatorial_bio         TEXT         NOT NULL,
    affiliated_institution VARCHAR(150),
    portfolio_urls         TEXT         NOT NULL DEFAULT '[]',
    authorized_by_id       UUID         NOT NULL REFERENCES users(id),
    authorized_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at             TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE curator_application_history (
    id              UUID PRIMARY KEY,
    application_id  UUID         NOT NULL REFERENCES curator_applications(id),
    actor_id        UUID         NOT NULL REFERENCES users(id),
    action          VARCHAR(32)  NOT NULL,
    previous_status VARCHAR(32),
    new_status      VARCHAR(32)  NOT NULL,
    reason          TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_curator_app_history_app
    ON curator_application_history (application_id, created_at DESC);

ALTER TABLE institutions
    ADD COLUMN supporting_documents    TEXT        NOT NULL DEFAULT '[]',
    ADD COLUMN verification_note       TEXT,
    ADD COLUMN verification_submitted_at TIMESTAMPTZ,
    ADD COLUMN verified_by_id          UUID        REFERENCES users(id),
    ADD COLUMN verified_at             TIMESTAMPTZ;

CREATE TABLE institution_verification_history (
    id              UUID PRIMARY KEY,
    institution_id  UUID         NOT NULL REFERENCES institutions(id),
    actor_id        UUID         NOT NULL REFERENCES users(id),
    action          VARCHAR(32)  NOT NULL,
    previous_status VARCHAR(32),
    new_status      VARCHAR(32)  NOT NULL,
    reason          TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_institution_verif_history_inst
    ON institution_verification_history (institution_id, created_at DESC);
