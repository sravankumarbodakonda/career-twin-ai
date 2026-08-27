package com.careertwin.api.service;

import com.careertwin.api.client.ai.AiServiceClient;
import com.careertwin.api.client.ai.ParseJobDescriptionResponseDto;
import com.careertwin.api.client.ai.RequirementMatchDto;
import com.careertwin.api.client.ai.ScoreMatchResponseDto;
import com.careertwin.api.dto.job.CreateJobRequest;
import com.careertwin.api.dto.job.JobMatchScoreResponse;
import com.careertwin.api.dto.job.TargetJobResponse;
import com.careertwin.api.entity.JobMatchScore;
import com.careertwin.api.entity.TargetJob;
import com.careertwin.api.entity.User;
import com.careertwin.api.entity.json.RequirementMatchJson;
import com.careertwin.api.repository.EvidenceItemRepository;
import com.careertwin.api.repository.JobMatchScoreRepository;
import com.careertwin.api.repository.TargetJobRepository;
import com.careertwin.api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private TargetJobRepository targetJobRepository;
    @Mock
    private EvidenceItemRepository evidenceItemRepository;
    @Mock
    private JobMatchScoreRepository jobMatchScoreRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AiServiceClient aiServiceClient;
    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private JobService jobService;

    @Test
    void createTargetJob_parsesRequirementsViaAiServiceAndPersists() {
        UUID userId = UUID.randomUUID();
        CreateJobRequest request = new CreateJobRequest("Backend Engineer", "Acme Corp", "Must know Java and Spring Boot");

        when(userRepository.getReferenceById(userId)).thenReturn(User.builder().build());
        when(aiServiceClient.parseJobDescription(request.rawDescription()))
                .thenReturn(new ParseJobDescriptionResponseDto(List.of("Java", "Spring Boot"), new float[384]));
        when(targetJobRepository.saveAndFlush(any(TargetJob.class))).thenAnswer(invocation -> {
            TargetJob job = invocation.getArgument(0);
            job.setId(UUID.randomUUID());
            return job;
        });

        TargetJobResponse response = jobService.createTargetJob(userId, request);

        assertThat(response.title()).isEqualTo("Backend Engineer");
        assertThat(response.parsedRequirements()).containsExactly("Java", "Spring Boot");
    }

    @Test
    void getOrComputeScore_returnsExistingScoreWithoutRecomputing() {
        UUID userId = UUID.randomUUID();
        UUID jobId = UUID.randomUUID();
        TargetJob job = TargetJob.builder().build();
        job.setId(jobId);
        JobMatchScore existingScore = JobMatchScore.builder()
                .targetJob(job)
                .overallScore(BigDecimal.valueOf(80.00))
                .breakdown(List.of(new RequirementMatchJson("Java", true, List.of(), 0.9)))
                .counterfactual(false)
                .build();

        when(targetJobRepository.findByIdAndUserId(jobId, userId)).thenReturn(Optional.of(job));
        when(jobMatchScoreRepository.findFirstByTargetJobIdAndCounterfactualFalseOrderByCreatedAtDesc(jobId))
                .thenReturn(Optional.of(existingScore));

        JobMatchScoreResponse response = jobService.getOrComputeScore(userId, jobId);

        assertThat(response.overallScore()).isEqualByComparingTo("80.00");
        verify(aiServiceClient, never()).scoreMatch(any());
    }

    @Test
    void getOrComputeScore_computesNewScoreWhenNoneExists() {
        UUID userId = UUID.randomUUID();
        UUID jobId = UUID.randomUUID();
        TargetJob job = TargetJob.builder().parsedRequirements(List.of("Java")).build();
        job.setId(jobId);

        when(targetJobRepository.findByIdAndUserId(jobId, userId)).thenReturn(Optional.of(job));
        when(jobMatchScoreRepository.findFirstByTargetJobIdAndCounterfactualFalseOrderByCreatedAtDesc(jobId))
                .thenReturn(Optional.empty());
        when(evidenceItemRepository.findByUserIdOrderByCreatedAtDesc(userId)).thenReturn(List.of());
        when(aiServiceClient.scoreMatch(any())).thenReturn(
                new ScoreMatchResponseDto(65.0, List.of(new RequirementMatchDto("Java", false, List.of(), 0.2))));
        when(jobMatchScoreRepository.saveAndFlush(any(JobMatchScore.class))).thenAnswer(invocation -> {
            JobMatchScore score = invocation.getArgument(0);
            score.setId(UUID.randomUUID());
            return score;
        });

        JobMatchScoreResponse response = jobService.getOrComputeScore(userId, jobId);

        assertThat(response.overallScore()).isEqualByComparingTo("65.00");
        verify(aiServiceClient).scoreMatch(any());
    }
}
