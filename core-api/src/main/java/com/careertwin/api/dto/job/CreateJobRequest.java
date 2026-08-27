package com.careertwin.api.dto.job;

import jakarta.validation.constraints.NotBlank;

public record CreateJobRequest(@NotBlank String title, String company, @NotBlank String rawDescription) {
}
