package com.careertwin.api.dto.evidence;

import com.careertwin.api.entity.enums.EvidenceCategory;

import java.time.OffsetDateTime;
import java.util.UUID;

public record EvidenceItemResponse(
        UUID id,
        UUID evidenceSourceId,
        String claimText,
        EvidenceCategory category,
        boolean verified,
        OffsetDateTime createdAt) {
}
