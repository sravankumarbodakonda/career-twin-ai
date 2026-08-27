package com.careertwin.api.dto.job;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record TargetJobResponse(
        UUID id,
        String title,
        String company,
        String rawDescription,
        List<String> parsedRequirements,
        OffsetDateTime createdAt) {
}
