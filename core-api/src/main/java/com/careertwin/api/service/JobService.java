package com.careertwin.api.service;

import com.careertwin.api.client.ai.AiServiceClient;
import com.careertwin.api.client.ai.EvidenceItemInputDto;
import com.careertwin.api.client.ai.HypotheticalClaimDto;
import com.careertwin.api.client.ai.ParseJobDescriptionResponseDto;
import com.careertwin.api.client.ai.RequirementMatchDto;
import com.careertwin.api.client.ai.ScoreCounterfactualRequestDto;
import com.careertwin.api.client.ai.ScoreMatchRequestDto;
import com.careertwin.api.client.ai.ScoreMatchResponseDto;
import com.careertwin.api.dto.job.CounterfactualRequest;
import com.careertwin.api.dto.job.CounterfactualResponse;
import com.careertwin.api.dto.job.CreateJobRequest;
import com.careertwin.api.dto.job.HypotheticalClaimRequest;
import com.careertwin.api.dto.job.JobMatchScoreResponse;
import com.careertwin.api.dto.job.RequirementMatchResponse;
import com.careertwin.api.dto.job.TargetJobResponse;
import com.careertwin.api.entity.EvidenceItem;
import com.careertwin.api.entity.JobMatchScore;
import com.careertwin.api.entity.TargetJob;
import com.careertwin.api.entity.User;
import com.careertwin.api.entity.enums.AuditActor;
import com.careertwin.api.entity.json.HypotheticalClaimJson;
import com.careertwin.api.entity.json.RequirementMatchJson;
import com.careertwin.api.exception.ResourceNotFoundException;
import com.careertwin.api.repository.EvidenceItemRepository;
import com.careertwin.api.repository.JobMatchScoreRepository;
import com.careertwin.api.repository.TargetJobRepository;
import com.careertwin.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobService {

    private final TargetJobRepository targetJobRepository;
    private final EvidenceItemRepository evidenceItemRepository;
    private final JobMatchScoreRepository jobMatchScoreRepository;
    private final UserRepository userRepository;
    private final AiServiceClient aiServiceClient;
    private final AuditLogService auditLogService;

    @Transactional
    public TargetJobResponse createTargetJob(UUID userId, CreateJobRequest request) {
        User user = userRepository.getReferenceById(userId);
        ParseJobDescriptionResponseDto parsed = aiServiceClient.parseJobDescription(request.rawDescription());

        TargetJob job = new TargetJob();
        job.setUser(user);
        job.setTitle(request.title());
        job.setCompany(request.company());
        job.setRawDescription(request.rawDescription());
        job.setParsedRequirements(parsed.parsedRequirements());
        job.setEmbedding(parsed.embedding());
        // flush (not just save) so @CreationTimestamp populates createdAt before the
        // response DTO is built below — otherwise it reads back null within this same
        // transaction, since Hibernate only fills generated-on-insert fields at flush time.
        job = targetJobRepository.saveAndFlush(job);

        auditLogService.record(userId, AuditActor.AGENT, "JOB_SAVED", "TargetJob", job.getId(),
                Map.of("requirementCount", parsed.parsedRequirements().size()));

        return toJobResponse(job);
    }

    public List<TargetJobResponse> listTargetJobs(UUID userId) {
        return targetJobRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toJobResponse)
                .toList();
    }

    @Transactional
    public JobMatchScoreResponse getOrComputeScore(UUID userId, UUID jobId) {
        TargetJob job = requireJob(userId, jobId);

        return jobMatchScoreRepository.findFirstByTargetJobIdAndCounterfactualFalseOrderByCreatedAtDesc(jobId)
                .map(this::toScoreResponse)
                .orElseGet(() -> computeAndPersistScore(userId, job, false, null));
    }

    @Transactional
    public CounterfactualResponse runCounterfactual(UUID userId, UUID jobId, CounterfactualRequest request) {
        TargetJob job = requireJob(userId, jobId);

        JobMatchScoreResponse current = getOrComputeScore(userId, jobId);

        List<HypotheticalClaimJson> hypotheticalJson = request.hypotheticalClaims().stream()
                .map(this::toHypotheticalJson)
                .toList();
        JobMatchScoreResponse simulated = computeAndPersistScore(userId, job, true, hypotheticalJson);

        double delta = simulated.overallScore().doubleValue() - current.overallScore().doubleValue();

        auditLogService.record(userId, AuditActor.AGENT, "COUNTERFACTUAL_RUN", "TargetJob", jobId,
                Map.of("scoreDelta", delta, "hypotheticalClaimCount", request.hypotheticalClaims().size()));

        return new CounterfactualResponse(current, simulated, delta);
    }

    private JobMatchScoreResponse computeAndPersistScore(UUID userId, TargetJob job, boolean counterfactual, List<HypotheticalClaimJson> hypotheticalClaims) {
        List<EvidenceItem> evidenceItems = evidenceItemRepository.findByUserIdOrderByCreatedAtDesc(userId);
        List<EvidenceItemInputDto> evidenceInputs = evidenceItems.stream()
                .map(this::toEvidenceInput)
                .toList();

        ScoreMatchResponseDto scoreResult;
        if (counterfactual) {
            List<HypotheticalClaimDto> hypotheticalDtos = hypotheticalClaims.stream()
                    .map(h -> new HypotheticalClaimDto(h.getClaimText(), h.getCategory().name().toLowerCase()))
                    .toList();
            scoreResult = aiServiceClient.scoreCounterfactual(
                    new ScoreCounterfactualRequestDto(evidenceInputs, job.getParsedRequirements(), hypotheticalDtos));
        } else {
            scoreResult = aiServiceClient.scoreMatch(new ScoreMatchRequestDto(evidenceInputs, job.getParsedRequirements()));
        }

        List<RequirementMatchJson> breakdown = scoreResult.breakdown().stream()
                .map(this::toBreakdownJson)
                .toList();

        JobMatchScore score = new JobMatchScore();
        score.setTargetJob(job);
        score.setOverallScore(BigDecimal.valueOf(scoreResult.overallScore()).setScale(2, RoundingMode.HALF_UP));
        score.setBreakdown(breakdown);
        score.setCounterfactual(counterfactual);
        score.setHypotheticalEvidence(hypotheticalClaims);
        score = jobMatchScoreRepository.saveAndFlush(score);

        if (!counterfactual) {
            auditLogService.record(userId, AuditActor.AGENT, "SCORE_COMPUTED", "TargetJob", job.getId(),
                    Map.of("overallScore", score.getOverallScore()));
        }

        return toScoreResponse(score);
    }

    private TargetJob requireJob(UUID userId, UUID jobId) {
        return targetJobRepository.findByIdAndUserId(jobId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Target job not found"));
    }

    private EvidenceItemInputDto toEvidenceInput(EvidenceItem item) {
        return new EvidenceItemInputDto(item.getId(), item.getClaimText(), item.getCategory().name().toLowerCase(), item.getEmbedding());
    }

    private HypotheticalClaimJson toHypotheticalJson(HypotheticalClaimRequest request) {
        return new HypotheticalClaimJson(request.claimText(), request.category());
    }

    private RequirementMatchJson toBreakdownJson(RequirementMatchDto dto) {
        return new RequirementMatchJson(dto.requirement(), dto.matched(), dto.matchedEvidenceItemIds(), dto.similarity());
    }

    private TargetJobResponse toJobResponse(TargetJob job) {
        return new TargetJobResponse(
                job.getId(), job.getTitle(), job.getCompany(), job.getRawDescription(),
                job.getParsedRequirements(), job.getCreatedAt());
    }

    private JobMatchScoreResponse toScoreResponse(JobMatchScore score) {
        List<RequirementMatchResponse> breakdown = score.getBreakdown().stream()
                .map(b -> new RequirementMatchResponse(b.getRequirement(), b.isMatched(), b.getMatchedEvidenceItemIds(), b.getSimilarity()))
                .toList();
        return new JobMatchScoreResponse(score.getId(), score.getTargetJob().getId(), score.getOverallScore(), breakdown, score.getCreatedAt());
    }
}
