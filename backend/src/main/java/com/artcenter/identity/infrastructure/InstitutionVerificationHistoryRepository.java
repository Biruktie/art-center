package com.artcenter.identity.infrastructure;

import com.artcenter.identity.domain.InstitutionVerificationHistoryEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InstitutionVerificationHistoryRepository
        extends JpaRepository<InstitutionVerificationHistoryEntry, UUID> {
    List<InstitutionVerificationHistoryEntry> findAllByInstitutionIdOrderByCreatedAtDesc(UUID institutionId);
}
