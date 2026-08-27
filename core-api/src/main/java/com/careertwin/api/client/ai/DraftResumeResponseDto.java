package com.careertwin.api.client.ai;

import com.careertwin.api.entity.json.ResumeContentJson;

public record DraftResumeResponseDto(String generationMode, ResumeContentJson content) {
}
