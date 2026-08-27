package com.careertwin.api.dto.job;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CounterfactualRequest(@NotEmpty @Valid List<HypotheticalClaimRequest> hypotheticalClaims) {
}
