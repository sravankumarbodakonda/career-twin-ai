package com.careertwin.api.service;

import com.careertwin.api.client.ai.AiServiceClient;
import com.careertwin.api.client.ai.ExtractedClaimDto;
import com.careertwin.api.client.ai.ParseGithubResponseDto;
import com.careertwin.api.dto.evidence.EvidenceItemResponse;
import com.careertwin.api.dto.evidence.EvidenceItemUpdateRequest;
import com.careertwin.api.dto.evidence.EvidenceSourceResponse;
import com.careertwin.api.entity.EvidenceItem;
import com.careertwin.api.entity.EvidenceSource;
import com.careertwin.api.entity.User;
import com.careertwin.api.entity.enums.AuditActor;
import com.careertwin.api.entity.enums.EvidenceCategory;
import com.careertwin.api.entity.enums.SourceType;
import com.careertwin.api.exception.ResourceNotFoundException;
import com.careertwin.api.repository.EvidenceItemRepository;
import com.careertwin.api.repository.EvidenceSourceRepository;
import com.careertwin.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EvidenceService {

    private final EvidenceSourceRepository evidenceSourceRepository;
    private final EvidenceItemRepository evidenceItemRepository;
    private final UserRepository userRepository;
    private final AiServiceClient aiServiceClient;
    private final TextExtractionService textExtractionService;
    private final AuditLogService auditLogService;

    @Transactional
    public EvidenceSourceResponse uploadResume(UUID userId, MultipartFile file) {
        String rawText = textExtractionService.extractText(file);
        List<ExtractedClaimDto> claims = aiServiceClient.parseResume(rawText);
        return persistEvidenceSource(userId, SourceType.RESUME, file.getOriginalFilename(), null, rawText, claims);
    }

    @Transactional
    public EvidenceSourceResponse ingestGithub(UUID userId, String repoUrl) {
        ParseGithubResponseDto parsed = aiServiceClient.parseGithubRepo(repoUrl);
        return persistEvidenceSource(userId, SourceType.GITHUB_REPO, null, repoUrl, parsed.rawText(), parsed.claims());
    }

    @Transactional
    public EvidenceSourceResponse uploadCertificate(UUID userId, MultipartFile file) {
        String rawText = textExtractionService.extractText(file);
        List<ExtractedClaimDto> claims = aiServiceClient.parseCertificate(rawText);
        return persistEvidenceSource(userId, SourceType.CERTIFICATE, file.getOriginalFilename(), null, rawText, claims);
    }

    private EvidenceSourceResponse persistEvidenceSource(
            UUID userId, SourceType sourceType, String filename, String sourceUrl, String rawText, List<ExtractedClaimDto> claims) {
        User user = userRepository.getReferenceById(userId);

        // saveAndFlush (not just save) so @CreationTimestamp populates ingestedAt/createdAt
        // before the response DTO is built below, within this same transaction.
        EvidenceSource source = evidenceSourceRepository.saveAndFlush(EvidenceSource.builder()
                .user(user)
                .sourceType(sourceType)
                .originalFilename(filename)
                .sourceUrl(sourceUrl)
                .rawText(rawText)
                .build());

        List<EvidenceItem> items = claims.stream()
                .map(claim -> buildEvidenceItem(user, source, claim))
                .map(evidenceItemRepository::save)
                .toList();
        evidenceItemRepository.flush();

        auditLogService.record(userId, AuditActor.AGENT, "EVIDENCE_INGESTED", "EvidenceSource", source.getId(),
                Map.of("sourceType", sourceType.name(), "claimCount", items.size()));

        return toSourceResponse(source, items);
    }

    private EvidenceItem buildEvidenceItem(User user, EvidenceSource source, ExtractedClaimDto claim) {
        EvidenceItem item = new EvidenceItem();
        item.setUser(user);
        item.setEvidenceSource(source);
        item.setClaimText(claim.claimText());
        item.setCategory(EvidenceCategory.valueOf(claim.category().toUpperCase()));
        item.setEmbedding(claim.embedding());
        item.setVerified(false);
        return item;
    }

    public List<EvidenceItemResponse> getEvidenceGraph(UUID userId) {
        return evidenceItemRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toItemResponse)
                .toList();
    }

    @Transactional
    public EvidenceItemResponse updateEvidenceItem(UUID userId, UUID evidenceItemId, EvidenceItemUpdateRequest request) {
        EvidenceItem item = evidenceItemRepository.findByIdAndUserId(evidenceItemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Evidence item not found"));

        if (request.verified() != null) {
            item.setVerified(request.verified());
        }
        if (request.claimText() != null && !request.claimText().isBlank()) {
            item.setClaimText(request.claimText());
        }

        auditLogService.record(userId, AuditActor.USER, "EVIDENCE_ITEM_UPDATED", "EvidenceItem", item.getId(), null);
        return toItemResponse(item);
    }

    private EvidenceSourceResponse toSourceResponse(EvidenceSource source, List<EvidenceItem> items) {
        return new EvidenceSourceResponse(
                source.getId(),
                source.getSourceType(),
                source.getOriginalFilename(),
                source.getSourceUrl(),
                source.getIngestedAt(),
                items.stream().map(this::toItemResponse).toList());
    }

    private EvidenceItemResponse toItemResponse(EvidenceItem item) {
        return new EvidenceItemResponse(
                item.getId(),
                item.getEvidenceSource().getId(),
                item.getClaimText(),
                item.getCategory(),
                item.isVerified(),
                item.getCreatedAt());
    }
}
