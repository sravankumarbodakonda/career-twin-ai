package com.careertwin.api.client.ai;

import java.util.List;

public record ScoreMatchResponseDto(double overallScore, List<RequirementMatchDto> breakdown) {
}
