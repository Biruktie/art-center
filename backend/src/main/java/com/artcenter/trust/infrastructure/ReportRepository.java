
package com.artcenter.trust.infrastructure;

import com.artcenter.trust.domain.Report;
import com.artcenter.trust.domain.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReportRepository extends JpaRepository<Report, UUID> {

    /**
     * Retrieves reports submitted by a particular user.
     */
    List<Report> findAllByReporterIdOrderByCreatedAtDesc(UUID reporterId);

    /**
     * Retrieves reports targeting a particular resource.
     */
    List<Report> findAllByTargetTypeAndTargetIdOrderByCreatedAtDesc(
            com.artcenter.trust.domain.ReportTargetType targetType,
            UUID targetId
    );

    /**
     * Retrieves reports by their review status.
     */
    List<Report> findAllByStatusOrderByCreatedAtAsc(ReportStatus status);

    /**
     * Checks whether a user has previously reported a particular target.
     */
    boolean existsByReporterIdAndTargetTypeAndTargetId(
            UUID reporterId,
            com.artcenter.trust.domain.ReportTargetType targetType,
            UUID targetId
    );
}
