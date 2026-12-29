CREATE TABLE exhibitions (
    id UUID PRIMARY KEY,
    title VARCHAR(160) NOT NULL,
    description TEXT NOT NULL,
    format VARCHAR(40) NOT NULL,
    organizer_type VARCHAR(24) NOT NULL,
    organizer_id UUID NOT NULL,
    created_by_id UUID NOT NULL REFERENCES users(id),
    assigned_curator_id UUID REFERENCES users(id),
    visibility VARCHAR(16) NOT NULL DEFAULT 'PRIVATE',
    status VARCHAR(24) NOT NULL DEFAULT 'DRAFT',
    starts_at TIMESTAMPTZ,
    ends_at TIMESTAMPTZ,
    open_call BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK (organizer_type IN ('CURATOR', 'INSTITUTION')),
    CHECK (visibility IN ('PUBLIC', 'UNLISTED', 'PRIVATE')),
    CHECK (status IN ('DRAFT', 'UNDER_REVIEW', 'UPCOMING', 'ACTIVE', 'CLOSED', 'ARCHIVED', 'REJECTED', 'CANCELLED')),
    CHECK (ends_at IS NULL OR starts_at IS NULL OR ends_at > starts_at)
);

CREATE TABLE exhibition_proposals (
    id UUID PRIMARY KEY,
    proposer_id UUID NOT NULL REFERENCES users(id),
    title VARCHAR(160) NOT NULL,
    description TEXT NOT NULL,
    format VARCHAR(40) NOT NULL,
    proposed_details TEXT,
    status VARCHAR(24) NOT NULL DEFAULT 'SUBMITTED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE exhibition_invitations (
    id UUID PRIMARY KEY,
    exhibition_id UUID NOT NULL REFERENCES exhibitions(id) ON DELETE CASCADE,
    artist_id UUID NOT NULL REFERENCES users(id),
    invited_by_id UUID NOT NULL REFERENCES users(id),
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    invited_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (exhibition_id, artist_id)
);

CREATE TABLE exhibition_submissions (
    id UUID PRIMARY KEY,
    exhibition_id UUID NOT NULL REFERENCES exhibitions(id) ON DELETE CASCADE,
    artwork_id UUID NOT NULL REFERENCES artworks(id),
    artist_id UUID NOT NULL REFERENCES users(id),
    invitation_id UUID REFERENCES exhibition_invitations(id),
    curator_note VARCHAR(500),
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    wall_slot INTEGER,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (exhibition_id, artwork_id)
);

CREATE TABLE exhibition_history (
    id UUID PRIMARY KEY,
    exhibition_id UUID NOT NULL REFERENCES exhibitions(id) ON DELETE CASCADE,
    actor_id UUID NOT NULL REFERENCES users(id),
    action VARCHAR(48) NOT NULL,
    previous_state VARCHAR(100),
    new_state VARCHAR(100),
    reason TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE exhibition_selection_history (
    id UUID PRIMARY KEY,
    submission_id UUID NOT NULL REFERENCES exhibition_submissions(id) ON DELETE CASCADE,
    actor_id UUID NOT NULL REFERENCES users(id),
    decision VARCHAR(16) NOT NULL,
    note TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_exhibitions_public_discovery ON exhibitions (status, visibility, starts_at);
CREATE INDEX idx_exhibition_submissions_exhibition ON exhibition_submissions (exhibition_id, created_at);
CREATE INDEX idx_exhibition_history_exhibition ON exhibition_history (exhibition_id, created_at DESC);
