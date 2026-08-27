package com.careertwin.api.dto.application;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateApplicationPackageRequest(@NotNull UUID targetJobId, @NotNull UUID resumeVersionId) {
}
