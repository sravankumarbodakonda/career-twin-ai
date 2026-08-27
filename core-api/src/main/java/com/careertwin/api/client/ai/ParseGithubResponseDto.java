package com.careertwin.api.client.ai;

import java.util.List;

public record ParseGithubResponseDto(String rawText, List<ExtractedClaimDto> claims) {
}
