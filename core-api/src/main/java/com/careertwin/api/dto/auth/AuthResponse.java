package com.careertwin.api.dto.auth;

import java.time.Instant;

public record AuthResponse(String token, Instant expiresAt, UserSummaryResponse user) {
}
