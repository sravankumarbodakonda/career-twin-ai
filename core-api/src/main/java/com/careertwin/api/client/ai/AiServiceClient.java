package com.careertwin.api.client.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * The only place in core-api that talks to ai-service. Every call carries the shared
 * internal-service token configured on the RestClient bean (see AiServiceClientConfig) —
 * ai-service rejects any request without it, since it is never meant to be reachable
 * from anywhere but this backend.
 */
@Component
@RequiredArgsConstructor
public class AiServiceClient {

    private final RestClient aiServiceRestClient;

    public List<ExtractedClaimDto> parseResume(String rawText) {
        ExtractedClaimDto[] result = aiServiceRestClient.post()
                .uri("/internal/parse/resume")
                .body(new ParseTextRequestDto(rawText))
                .retrieve()
                .body(ExtractedClaimDto[].class);
        return List.of(result == null ? new ExtractedClaimDto[0] : result);
    }

    public ParseGithubResponseDto parseGithubRepo(String repoUrl) {
        return aiServiceRestClient.post()
                .uri("/internal/parse/github")
                .body(new ParseGithubRequestDto(repoUrl))
                .retrieve()
                .body(ParseGithubResponseDto.class);
    }

    public List<ExtractedClaimDto> parseCertificate(String rawText) {
        ExtractedClaimDto[] result = aiServiceRestClient.post()
                .uri("/internal/parse/certificate")
                .body(new ParseTextRequestDto(rawText))
                .retrieve()
                .body(ExtractedClaimDto[].class);
        return List.of(result == null ? new ExtractedClaimDto[0] : result);
    }

    public ParseJobDescriptionResponseDto parseJobDescription(String rawDescription) {
        return aiServiceRestClient.post()
                .uri("/internal/parse/job-description")
                .body(new ParseJobDescriptionRequestDto(rawDescription))
                .retrieve()
                .body(ParseJobDescriptionResponseDto.class);
    }

    public ScoreMatchResponseDto scoreMatch(ScoreMatchRequestDto request) {
        return aiServiceRestClient.post()
                .uri("/internal/score/match")
                .body(request)
                .retrieve()
                .body(ScoreMatchResponseDto.class);
    }

    public ScoreMatchResponseDto scoreCounterfactual(ScoreCounterfactualRequestDto request) {
        return aiServiceRestClient.post()
                .uri("/internal/score/counterfactual")
                .body(request)
                .retrieve()
                .body(ScoreMatchResponseDto.class);
    }

    public DraftResumeResponseDto draftResume(DraftResumeRequestDto request) {
        return aiServiceRestClient.post()
                .uri("/internal/resumes/draft")
                .body(request)
                .retrieve()
                .body(DraftResumeResponseDto.class);
    }
}
