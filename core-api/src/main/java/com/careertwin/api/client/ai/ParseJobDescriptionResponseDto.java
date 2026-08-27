package com.careertwin.api.client.ai;

import java.util.List;

public record ParseJobDescriptionResponseDto(List<String> parsedRequirements, float[] embedding) {
}
