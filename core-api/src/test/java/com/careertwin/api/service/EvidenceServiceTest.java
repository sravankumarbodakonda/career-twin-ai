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
import com.careertwin.api.entity.enums.EvidenceCategory;
import com.careertwin.api.exception.ResourceNotFoundException;
import com.careertwin.api.repository.EvidenceItemRepository;
import com.careertwin.api.repository.EvidenceSourceRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EvidenceServiceTest {

    @Mock
    private EvidenceSourceRepository evidenceSourceRepository;
    @Mock
    private EvidenceItemRepository evidenceItemRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AiServiceClient aiServiceClient;
    @Mock
    private TextExtractionService textExtractionService;
    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private EvidenceService evidenceService;

    @Test
    void ingestGithub_persistsOneEvidenceItemPerExtractedClaim() {
        UUID userId = UUID.randomUUID();
        when(userRepository.getReferenceById(userId)).thenReturn(User.builder().build());
        when(aiServiceClient.parseGithubRepo("https://github.com/octocat/Hello-World"))
                .thenReturn(new ParseGithubResponseDto("Repository: octocat/Hello-World",
                        List.of(new ExtractedClaimDto("Repository: octocat/Hello-World", "skill", new float[384]))));
        when(evidenceSourceRepository.saveAndFlush(any(EvidenceSource.class))).thenAnswer(invocation -> {
            EvidenceSource source = invocation.getArgument(0);
            source.setId(UUID.randomUUID());
            return source;
        });
        when(evidenceItemRepository.save(any(EvidenceItem.class))).thenAnswer(invocation -> {
            EvidenceItem item = invocation.getArgument(0);
            item.setId(UUID.randomUUID());
            return item;
        });

        EvidenceSourceResponse response = evidenceService.ingestGithub(userId, "https://github.com/octocat/Hello-World");

        assertThat(response.evidenceItems()).hasSize(1);
        assertThat(response.evidenceItems().get(0).category()).isEqualTo(EvidenceCategory.SKILL);
        assertThat(response.evidenceItems().get(0).verified()).isFalse();
    }

    @Test
    void updateEvidenceItem_marksVerified() {
        UUID userId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        EvidenceItem item = new EvidenceItem();
        item.setId(itemId);
        item.setClaimText("Proficient in Java");
        item.setCategory(EvidenceCategory.SKILL);
        item.setVerified(false);
        item.setEvidenceSource(EvidenceSource.builder().build());

        when(evidenceItemRepository.findByIdAndUserId(itemId, userId)).thenReturn(Optional.of(item));

        EvidenceItemResponse response = evidenceService.updateEvidenceItem(userId, itemId, new EvidenceItemUpdateRequest(true, null));

        assertThat(response.verified()).isTrue();
    }

    @Test
    void updateEvidenceItem_rejectsUnknownItem() {
        UUID userId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        when(evidenceItemRepository.findByIdAndUserId(itemId, userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> evidenceService.updateEvidenceItem(userId, itemId, new EvidenceItemUpdateRequest(true, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
