package com.careertwin.api.dto.job;

public record CounterfactualResponse(
        JobMatchScoreResponse currentScore,
        JobMatchScoreResponse simulatedScore,
        double scoreDelta) {
}
