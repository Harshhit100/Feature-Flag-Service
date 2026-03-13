package com.featureflags.repository;

import com.featureflags.entity.FlagAuditLog;
import com.featureflags.enums.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface FlagAuditLogRepository extends JpaRepository<FlagAuditLog, UUID> {

    @Query("""
        SELECT al FROM FlagAuditLog al
        LEFT JOIN FETCH al.user u
        LEFT JOIN FETCH al.environment e
        WHERE al.flag.id = :flagId
        AND (:action IS NULL OR al.action = :action)
        AND (CAST(:from AS timestamp) IS NULL OR al.createdAt >= :from)
        AND (CAST(:to AS timestamp) IS NULL OR al.createdAt <= :to)
        ORDER BY al.createdAt DESC
        """)
    Page<FlagAuditLog> findByFlagIdWithFilters(
            @Param("flagId") UUID flagId,
            @Param("action") AuditAction action,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable);

    @Query("""
            SELECT al FROM FlagAuditLog al
            LEFT JOIN FETCH al.flag f
            LEFT JOIN FETCH al.user u
            WHERE (:userId IS NULL OR al.user.id = :userId)
            ORDER BY al.createdAt DESC
            """)
    Page<FlagAuditLog> findAllWithFilters(@Param("userId") UUID userId, Pageable pageable);
}
