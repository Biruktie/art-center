package com.artcenter.identity.infrastructure;

import com.artcenter.identity.domain.RoleAuthorizationHistoryEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RoleAuthorizationHistoryRepository extends JpaRepository<RoleAuthorizationHistoryEntry, UUID> {
    List<RoleAuthorizationHistoryEntry> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    List<RoleAuthorizationHistoryEntry> findAllByUserIdAndRoleTypeOrderByCreatedAtDesc(UUID userId, String roleType);
}
