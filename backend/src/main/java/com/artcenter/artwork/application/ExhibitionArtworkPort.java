package com.artcenter.artwork.application;

import java.util.UUID;

/** Narrow cross-module artwork ownership and eligibility facade for exhibition submissions. */
public interface ExhibitionArtworkPort {
    void requireOwnedEligibleArtwork(UUID artworkId, UUID artistId);
}
