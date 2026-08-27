package com.careertwin.api.dto.evidence;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record GithubEvidenceRequest(
        @NotBlank
        @Pattern(regexp = "^https://github\\.com/[\\w.-]+/[\\w.-]+/?$", message = "must be a public GitHub repository URL")
        String repoUrl) {
}
