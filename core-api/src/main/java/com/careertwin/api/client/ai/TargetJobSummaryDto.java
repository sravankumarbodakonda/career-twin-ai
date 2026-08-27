package com.careertwin.api.client.ai;

import java.util.List;

public record TargetJobSummaryDto(String title, String company, List<String> parsedRequirements) {
}
