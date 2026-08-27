package com.careertwin.api.dto.job;

import java.util.List;
import java.util.UUID;

public record RequirementMatchResponse(
        String requirement,
        boolean matched,
        List<UUID> matchedEvidenceItemIds,
        double similarity) {
}
