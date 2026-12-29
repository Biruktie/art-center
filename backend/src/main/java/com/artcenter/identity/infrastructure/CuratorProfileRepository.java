package com.artcenter.identity.infrastructure;

import com.artcenter.identity.domain.CuratorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CuratorProfileRepository extends JpaRepository<CuratorProfile, UUID> {
}
