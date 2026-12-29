package com.artcenter.identity.infrastructure;

import com.artcenter.identity.domain.CuratorApplicationHistoryEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CuratorApplicationHistoryRepository extends JpaRepository<CuratorApplicationHistoryEntry, UUID> {
    List<CuratorApplicationHistoryEntry> findAllByApplicationIdOrderByCreatedAtDesc(UUID applicationId);
}
