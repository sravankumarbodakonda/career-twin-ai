package com.careertwin.api.dto.application;

import com.careertwin.api.entity.enums.ApplicationStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ApplicationPackageResponse(
        UUID id,
        UUID targetJobId,
        UUID resumeVersionId,
        ApplicationStatus status,
        UUID reviewedBy,
        OffsetDateTime reviewedAt,
        OffsetDateTime createdAt) {
}
