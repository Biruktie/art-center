package com.artcenter.artwork.application;

import com.artcenter.artwork.domain.Artwork;
import com.artcenter.artwork.domain.LifecycleState;
import com.artcenter.artwork.infrastructure.ArtworkRepository;
import com.artcenter.common.exception.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ExhibitionArtworkService implements ExhibitionArtworkPort {
    private final ArtworkRepository artworks;

    public ExhibitionArtworkService(ArtworkRepository artworks) {
        this.artworks = artworks;
    }

    @Override
    @Transactional(readOnly = true)
    public void requireOwnedEligibleArtwork(UUID artworkId, UUID artistId) {
        Artwork artwork = artworks.findById(artworkId).orElseThrow(() -> new DomainException(
                HttpStatus.NOT_FOUND, "ARTWORK_NOT_FOUND", "Artwork was not found."));
        if (!artwork.getArtistId().equals(artistId)) {
            throw new DomainException(HttpStatus.FORBIDDEN, "ARTWORK_FORBIDDEN",
                    "Artists may submit only their own artwork.");
        }
        if (artwork.getLifecycleState() != LifecycleState.PUBLISHED) {
            throw new DomainException(HttpStatus.CONFLICT, "ARTWORK_NOT_ELIGIBLE",
                    "Only published artwork can be submitted to an exhibition.");
        }
    }
}
