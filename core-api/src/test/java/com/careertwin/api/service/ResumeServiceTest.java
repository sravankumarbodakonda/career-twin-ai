package com.careertwin.api.service;

import com.careertwin.api.client.ai.AiServiceClient;
import com.careertwin.api.client.ai.DraftResumeRequestDto;
import com.careertwin.api.client.ai.DraftResumeResponseDto;
import com.careertwin.api.dto.resume.ResumeVersionResponse;
import com.careertwin.api.entity.EvidenceItem;
import com.careertwin.api.entity.EvidenceSource;
import com.careertwin.api.entity.ResumeVersion;
import com.careertwin.api.entity.TargetJob;
import com.careertwin.api.entity.User;
import com.careertwin.api.entity.enums.EvidenceCategory;
import com.careertwin.api.entity.json.ResumeContentJson;
import com.careertwin.api.entity.json.ResumeSectionJson;
import com.careertwin.api.exception.ResourceNotFoundException;
import com.careertwin.api.repository.EvidenceItemRepository;
import com.careertwin.api.repository.ResumeVersionRepository;
import com.careertwin.api.repository.TargetJobRepository;
import com.careertwin.api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumeServiceTest {

    @Mock
    private ResumeVersionRepository resumeVersionRepository;
    @Mock
    private TargetJobRepository targetJobRepository;
    @Mock
    private EvidenceItemRepository evidenceItemRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AiServiceClient aiServiceClient;
    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private ResumeService resumeService;

    private EvidenceItem evidenceItem(boolean verified) {
        EvidenceItem item = new EvidenceItem();
        item.setId(UUID.randomUUID());
        item.setClaimText("Built a REST API with Spring Boot");
        item.setCategory(EvidenceCategory.PROJECT);
        item.setVerified(verified);
        item.setEvidenceSource(EvidenceSource.builder().build());
        item.setEmbedding(new float[384]);
        return item;
    }

    @Test
    void generateResumeVersion_onlyUsesVerifiedEvidence() {
        UUID userId = UUID.randomUUID();
        UUID jobId = UUID.randomUUID();
        TargetJob job = TargetJob.builder().title("Backend Engineer").parsedRequirements(List.of("Java")).build();
        job.setId(jobId);

        when(targetJobRepository.findByIdAndUserId(jobId, userId)).thenReturn(Optional.of(job));
        when(userRepository.getReferenceById(userId)).thenReturn(User.builder().build());
        when(evidenceItemRepository.findByUserIdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(evidenceItem(true), evidenceItem(false)));
        when(aiServiceClient.draftResume(any())).thenReturn(new DraftResumeResponseDto(
                "template", new ResumeContentJson(List.of(new ResumeSectionJson("Projects", List.of("Built a REST API with Spring Boot"))))));
        when(resumeVersionRepository.findFirstByTargetJobIdOrderByVersionNumberDesc(jobId)).thenReturn(Optional.empty());
        when(resumeVersionRepository.saveAndFlush(any(ResumeVersion.class))).thenAnswer(invocation -> {
            ResumeVersion version = invocation.getArgument(0);
            version.setId(UUID.randomUUID());
            return version;
        });

        ResumeVersionResponse response = resumeService.generateResumeVersion(userId, jobId);

        assertThat(response.versionNumber()).isEqualTo(1);
        verify(aiServiceClient).draftResume(org.mockito.ArgumentMatchers.argThat(
                (DraftResumeRequestDto request) -> request.evidenceItems().size() == 1));
    }

    @Test
    void generateResumeVersion_incrementsVersionNumber() {
        UUID userId = UUID.randomUUID();
        UUID jobId = UUID.randomUUID();
        TargetJob job = TargetJob.builder().title("Backend Engineer").parsedRequirements(List.of()).build();
        job.setId(jobId);
        ResumeVersion existing = new ResumeVersion();
        existing.setVersionNumber(2);

        when(targetJobRepository.findByIdAndUserId(jobId, userId)).thenReturn(Optional.of(job));
        when(userRepository.getReferenceById(userId)).thenReturn(User.builder().build());
        when(evidenceItemRepository.findByUserIdOrderByCreatedAtDesc(userId)).thenReturn(List.of());
        when(aiServiceClient.draftResume(any())).thenReturn(new DraftResumeResponseDto("template", new ResumeContentJson(List.of())));
        when(resumeVersionRepository.findFirstByTargetJobIdOrderByVersionNumberDesc(jobId)).thenReturn(Optional.of(existing));
        when(resumeVersionRepository.saveAndFlush(any(ResumeVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResumeVersionResponse response = resumeService.generateResumeVersion(userId, jobId);

        assertThat(response.versionNumber()).isEqualTo(3);
    }

    @Test
    void generateResumeVersion_rejectsUnknownJob() {
        UUID userId = UUID.randomUUID();
        UUID jobId = UUID.randomUUID();
        when(targetJobRepository.findByIdAndUserId(jobId, userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> resumeService.generateResumeVersion(userId, jobId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(aiServiceClient, never()).draftResume(any());
    }
}
