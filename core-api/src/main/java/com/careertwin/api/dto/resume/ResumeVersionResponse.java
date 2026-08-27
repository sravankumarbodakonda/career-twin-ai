package com.careertwin.api.dto.resume;

import com.careertwin.api.entity.enums.GenerationMode;
import com.careertwin.api.entity.json.ResumeContentJson;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ResumeVersionResponse(
        UUID id,
        UUID targetJobId,
        int versionNumber,
        GenerationMode generationMode,
        ResumeContentJson content,
        OffsetDateTime createdAt) {
}
