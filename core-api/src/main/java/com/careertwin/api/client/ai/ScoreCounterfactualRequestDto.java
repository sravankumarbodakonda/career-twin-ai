package com.careertwin.api.client.ai;

import java.util.List;

public record ScoreCounterfactualRequestDto(
        List<EvidenceItemInputDto> evidenceItems,
        List<String> parsedRequirements,
        List<HypotheticalClaimDto> hypotheticalClaims) {
}
