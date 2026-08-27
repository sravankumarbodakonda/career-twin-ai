package com.careertwin.api.service;

import com.careertwin.api.dto.audit.AuditLogEntryResponse;
import com.careertwin.api.entity.AuditLogEntry;
import com.careertwin.api.entity.User;
import com.careertwin.api.entity.enums.AuditActor;
import com.careertwin.api.repository.AuditLogRepository;
import com.careertwin.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

/**
 * The single write path for the audit_log table. No other class in this codebase should
 * call auditLogRepository directly — routing every entry through here keeps the "who did
 * what, when, and why" story consistent, and keeps the table genuinely append-only in
 * practice (this service never updates or deletes an existing entry).
 */
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    @Transactional
    public void record(UUID userId, AuditActor actor, String actionType, String entityType, UUID entityId, Map<String, Object> details) {
        User user = userId == null ? null : userRepository.getReferenceById(userId);
        AuditLogEntry entry = AuditLogEntry.builder()
                .user(user)
                .actor(actor)
                .actionType(actionType)
                .entityType(entityType)
                .entityId(entityId)
                .details(details)
                .build();
        auditLogRepository.save(entry);
    }

    public Page<AuditLogEntryResponse> getForUser(UUID userId, Pageable pageable) {
        return auditLogRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::toResponse);
    }

    private AuditLogEntryResponse toResponse(AuditLogEntry entry) {
        return new AuditLogEntryResponse(
                entry.getId(),
                entry.getActor(),
                entry.getActionType(),
                entry.getEntityType(),
                entry.getEntityId(),
                entry.getDetails(),
                entry.getCreatedAt());
    }
}
