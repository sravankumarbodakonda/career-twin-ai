package com.careertwin.api.dto.audit;

import com.careertwin.api.entity.enums.AuditActor;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record AuditLogEntryResponse(
        UUID id,
        AuditActor actor,
        String actionType,
        String entityType,
        UUID entityId,
        Map<String, Object> details,
        OffsetDateTime createdAt) {
}
