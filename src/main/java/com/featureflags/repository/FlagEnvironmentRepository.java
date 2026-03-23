package com.featureflags.repository;

import com.featureflags.entity.FlagEnvironment;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FlagEnvironmentRepository extends JpaRepository<FlagEnvironment, UUID> {

    @Cacheable(value = "flagEnvironments", key = "#flagKey + ':' + #envName")
    @Query("""
            SELECT fe FROM FlagEnvironment fe
            JOIN FETCH fe.environment e
            JOIN FETCH fe.flag f
            WHERE f.key = :flagKey AND e.name = :envName
            """)
    Optional<FlagEnvironment> findByFlagKeyAndEnvironmentName(
            @Param("flagKey") String flagKey,
            @Param("envName") String envName);

    @Query("""
            SELECT fe FROM FlagEnvironment fe
            JOIN FETCH fe.environment e
            LEFT JOIN FETCH fe.rules r
            WHERE fe.flag.id = :flagId
            ORDER BY e.name ASC
            """)
    List<FlagEnvironment> findAllByFlagIdWithRules(@Param("flagId") UUID flagId);

    Optional<FlagEnvironment> findByFlagIdAndEnvironmentId(UUID flagId, UUID environmentId);

    @Cacheable(value = "flagEnvironments", key = "'bulk:' + #envName")
    @Query("""
            SELECT fe FROM FlagEnvironment fe
            JOIN FETCH fe.flag f
            JOIN FETCH fe.environment e
            WHERE e.name = :envName AND fe.enabled = true AND f.archived = false
            """)
    List<FlagEnvironment> findAllEnabledByEnvironmentName(@Param("envName") String envName);
}
