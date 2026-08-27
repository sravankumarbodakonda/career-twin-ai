package com.careertwin.api.service;

import com.careertwin.api.client.ai.AiServiceClient;
import com.careertwin.api.client.ai.DraftResumeRequestDto;
import com.careertwin.api.client.ai.DraftResumeResponseDto;
import com.careertwin.api.client.ai.EvidenceItemInputDto;
import com.careertwin.api.client.ai.TargetJobSummaryDto;
import com.careertwin.api.dto.resume.ResumeVersionResponse;
import com.careertwin.api.entity.EvidenceItem;
import com.careertwin.api.entity.ResumeVersion;
import com.careertwin.api.entity.TargetJob;
import com.careertwin.api.entity.User;
import com.careertwin.api.entity.enums.AuditActor;
import com.careertwin.api.entity.enums.GenerationMode;
import com.careertwin.api.exception.ResourceNotFoundException;
import com.careertwin.api.repository.EvidenceItemRepository;
import com.careertwin.api.repository.ResumeVersionRepository;
import com.careertwin.api.repository.TargetJobRepository;
import com.careertwin.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Every resume version drafted here is built only from the caller's verified evidence
 * items — this is the enforcement point for career-twin-ai's central promise that a
 * generated resume never states anything the evidence graph doesn't back.
 */
@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeVersionRepository resumeVersionRepository;
    private final TargetJobRepository targetJobRepository;
    private final EvidenceItemRepository evidenceItemRepository;
    private final UserRepository userRepository;
    private final AiServiceClient aiServiceClient;
    private final AuditLogService auditLogService;

    @Transactional
    public ResumeVersionResponse generateResumeVersion(UUID userId, UUID jobId) {
        TargetJob job = targetJobRepository.findByIdAndUserId(jobId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Target job not found"));
        User user = userRepository.getReferenceById(userId);

        List<EvidenceItem> verifiedEvidence = evidenceItemRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(EvidenceItem::isVerified)
                .toList();

        List<EvidenceItemInputDto> evidenceInputs = verifiedEvidence.stream()
                .map(item -> new EvidenceItemInputDto(item.getId(), item.getClaimText(), item.getCategory().name().toLowerCase(), item.getEmbedding()))
                .toList();

        DraftResumeResponseDto drafted = aiServiceClient.draftResume(new DraftResumeRequestDto(
                evidenceInputs,
                new TargetJobSummaryDto(job.getTitle(), job.getCompany(), job.getParsedRequirements())));

        int nextVersion = resumeVersionRepository.findFirstByTargetJobIdOrderByVersionNumberDesc(jobId)
                .map(v -> v.getVersionNumber() + 1)
                .orElse(1);

        ResumeVersion version = new ResumeVersion();
        version.setUser(user);
        version.setTargetJob(job);
        version.setVersionNumber(nextVersion);
        version.setContent(drafted.content());
        version.setGenerationMode(GenerationMode.valueOf(drafted.generationMode().toUpperCase()));
        version = resumeVersionRepository.saveAndFlush(version);

        auditLogService.record(userId, AuditActor.AGENT, "RESUME_DRAFTED", "ResumeVersion", version.getId(),
                Map.of("versionNumber", nextVersion, "generationMode", drafted.generationMode(), "evidenceItemCount", verifiedEvidence.size()));

        return toResponse(version);
    }

    public List<ResumeVersionResponse> listVersions(UUID userId, UUID jobId) {
        targetJobRepository.findByIdAndUserId(jobId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Target job not found"));
        return resumeVersionRepository.findByTargetJobIdOrderByVersionNumberDesc(jobId).stream()
                .map(this::toResponse)
                .toList();
    }

    private ResumeVersionResponse toResponse(ResumeVersion version) {
        return new ResumeVersionResponse(
                version.getId(), version.getTargetJob().getId(), version.getVersionNumber(),
                version.getGenerationMode(), version.getContent(), version.getCreatedAt());
    }
}
