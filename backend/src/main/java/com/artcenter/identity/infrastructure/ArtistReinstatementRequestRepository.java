package com.artcenter.identity.infrastructure;

import com.artcenter.identity.domain.ApplicationStatus;
import com.artcenter.identity.domain.ArtistReinstatementRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ArtistReinstatementRequestRepository extends JpaRepository<ArtistReinstatementRequest, UUID> {
    boolean existsByArtistIdAndStatus(UUID artistId, ApplicationStatus status);

    Optional<ArtistReinstatementRequest> findTopByArtistIdOrderBySubmittedAtDesc(UUID artistId);

    Page<ArtistReinstatementRequest> findByStatus(ApplicationStatus status, Pageable pageable);
}
