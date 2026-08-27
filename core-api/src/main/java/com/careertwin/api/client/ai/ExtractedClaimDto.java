package com.careertwin.api.client.ai;

public record ExtractedClaimDto(String claimText, String category, float[] embedding) {
}
