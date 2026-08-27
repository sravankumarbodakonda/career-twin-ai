package com.careertwin.api.repository;

import com.careertwin.api.entity.AuditLogEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLogEntry, UUID> {
    Page<AuditLogEntry> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
}
