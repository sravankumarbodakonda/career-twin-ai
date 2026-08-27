package com.careertwin.api.repository;

import com.careertwin.api.entity.TargetJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TargetJobRepository extends JpaRepository<TargetJob, UUID> {
    List<TargetJob> findByUserIdOrderByCreatedAtDesc(UUID userId);

    Optional<TargetJob> findByIdAndUserId(UUID id, UUID userId);
}
