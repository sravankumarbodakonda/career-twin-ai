package com.careertwin.api.dto.auth;

import java.util.UUID;

public record UserSummaryResponse(UUID id, String email, String displayName) {
}
