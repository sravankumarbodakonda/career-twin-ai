package com.careertwin.api.dto.job;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record JobMatchScoreResponse(
        UUID id,
        UUID targetJobId,
        BigDecimal overallScore,
        List<RequirementMatchResponse> breakdown,
        OffsetDateTime computedAt) {
}
