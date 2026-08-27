package com.careertwin.api.repository;

import com.careertwin.api.entity.ResumeVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResumeVersionRepository extends JpaRepository<ResumeVersion, UUID> {
    List<ResumeVersion> findByTargetJobIdOrderByVersionNumberDesc(UUID targetJobId);

    Optional<ResumeVersion> findFirstByTargetJobIdOrderByVersionNumberDesc(UUID targetJobId);
}
