package com.careertwin.api.repository;

import com.careertwin.api.entity.EvidenceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EvidenceItemRepository extends JpaRepository<EvidenceItem, UUID> {
    List<EvidenceItem> findByUserIdOrderByCreatedAtDesc(UUID userId);

    Optional<EvidenceItem> findByIdAndUserId(UUID id, UUID userId);

    List<EvidenceItem> findByEvidenceSourceId(UUID evidenceSourceId);
}
