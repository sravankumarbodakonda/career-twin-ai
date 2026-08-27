package com.careertwin.api.client.ai;

import java.util.List;

public record DraftResumeRequestDto(List<EvidenceItemInputDto> evidenceItems, TargetJobSummaryDto targetJob) {
}
