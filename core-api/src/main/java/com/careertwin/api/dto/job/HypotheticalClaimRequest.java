package com.careertwin.api.dto.job;

import com.careertwin.api.entity.enums.EvidenceCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record HypotheticalClaimRequest(@NotBlank String claimText, @NotNull EvidenceCategory category) {
}
