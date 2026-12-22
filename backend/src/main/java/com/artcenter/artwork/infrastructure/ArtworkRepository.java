package com.artcenter.artwork.infrastructure;

import com.artcenter.artwork.domain.Artwork;
import com.artcenter.artwork.domain.LifecycleState;
import com.artcenter.artwork.domain.Visibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

public interface ArtworkRepository extends JpaRepository<Artwork, UUID> {
    List<Artwork> findByArtistIdAndLifecycleStateAndVisibilityOrderByUpdatedAtDesc(
            UUID artistId,
            LifecycleState lifecycleState,
            Visibility visibility
    );

    Optional<Artwork> findByIdAndArtistId(UUID id, UUID artistId);
}
