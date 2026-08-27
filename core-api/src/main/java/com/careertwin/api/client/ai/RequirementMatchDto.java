package com.careertwin.api.client.ai;

import java.util.List;
import java.util.UUID;

public record RequirementMatchDto(String requirement, boolean matched, List<UUID> matchedEvidenceItemIds, double similarity) {
}
