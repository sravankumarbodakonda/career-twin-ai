package com.careertwin.api.dto.evidence;

import com.careertwin.api.entity.enums.SourceType;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record EvidenceSourceResponse(
        UUID id,
        SourceType sourceType,
        String originalFilename,
        String sourceUrl,
        OffsetDateTime ingestedAt,
        List<EvidenceItemResponse> evidenceItems) {
}
