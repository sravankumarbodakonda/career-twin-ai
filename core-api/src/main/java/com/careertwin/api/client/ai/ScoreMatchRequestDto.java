package com.careertwin.api.client.ai;

import java.util.List;

public record ScoreMatchRequestDto(List<EvidenceItemInputDto> evidenceItems, List<String> parsedRequirements) {
}
