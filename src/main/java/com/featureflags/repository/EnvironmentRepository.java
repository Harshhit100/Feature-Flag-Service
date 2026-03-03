package com.featureflags.repository;

import com.featureflags.entity.Environment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EnvironmentRepository extends JpaRepository<Environment, UUID> {
    Optional<Environment> findByName(String name);
    List<Environment> findAllByActiveTrueOrderByNameAsc();
    boolean existsByName(String name);
}
