package com.featureflags.repository;

import com.featureflags.entity.FeatureFlag;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FeatureFlagRepository extends JpaRepository<FeatureFlag, UUID> {

    @Cacheable(value = "flags", key = "#key")
    Optional<FeatureFlag> findByKey(String key);

    boolean existsByKey(String key);

    @Query("""
       SELECT f FROM FeatureFlag f
       WHERE (:search IS NULL 
              OR LOWER(f.name) LIKE LOWER(CONCAT('%', CAST(:search as string), '%'))
              OR LOWER(f.key) LIKE LOWER(CONCAT('%', CAST(:search as string), '%')))
       AND (:project IS NULL OR f.project = :project)
       AND (:archived IS NULL OR f.archived = :archived)
       ORDER BY f.createdAt DESC
       """)
    Page<FeatureFlag> findAllWithFilters(
            @Param("search") String search,
            @Param("project") String project,
            @Param("archived") Boolean archived,
            Pageable pageable);

    @Query("SELECT DISTINCT f.project FROM FeatureFlag f WHERE f.project IS NOT NULL ORDER BY f.project")
    List<String> findDistinctProjects();

    @Query("""
            SELECT f FROM FeatureFlag f
            JOIN FETCH f.environments fe
            JOIN FETCH fe.environment e
            WHERE f.key = :key AND e.name = :envName AND f.archived = false
            """)
    Optional<FeatureFlag> findByKeyWithEnvironment(@Param("key") String key, @Param("envName") String envName);
}
