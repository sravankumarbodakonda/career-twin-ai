package com.careertwin.api.repository;

import com.careertwin.api.entity.ApplicationPackage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApplicationPackageRepository extends JpaRepository<ApplicationPackage, UUID> {
    List<ApplicationPackage> findByUserIdOrderByCreatedAtDesc(UUID userId);

    Optional<ApplicationPackage> findByIdAndUserId(UUID id, UUID userId);
}
