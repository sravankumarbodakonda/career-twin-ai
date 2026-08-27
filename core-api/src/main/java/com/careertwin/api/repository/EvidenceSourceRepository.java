package com.careertwin.api.repository;

import com.careertwin.api.entity.EvidenceSource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EvidenceSourceRepository extends JpaRepository<EvidenceSource, UUID> {
    List<EvidenceSource> findByUserIdOrderByIngestedAtDesc(UUID userId);
}
