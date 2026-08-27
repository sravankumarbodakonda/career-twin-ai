package com.careertwin.api.integration;

import com.careertwin.api.entity.EvidenceItem;
import com.careertwin.api.entity.EvidenceSource;
import com.careertwin.api.entity.User;
import com.careertwin.api.entity.enums.EvidenceCategory;
import com.careertwin.api.entity.enums.SourceType;
import com.careertwin.api.repository.EvidenceItemRepository;
import com.careertwin.api.repository.EvidenceSourceRepository;
import com.careertwin.api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

/**
 * Proves the Flyway migration (V1__init_schema.sql) actually applies cleanly against real
 * PostgreSQL + pgvector, and that PgVectorUserType round-trips a float[] through the
 * vector(384) column without precision loss beyond float rounding.
 */
class EvidenceItemPersistenceIT extends AbstractIntegrationTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EvidenceSourceRepository evidenceSourceRepository;
    @Autowired
    private EvidenceItemRepository evidenceItemRepository;

    @Test
    @Transactional
    void embeddingRoundTripsThroughPgVectorColumn() {
        User user = userRepository.save(User.builder()
                .email("evidence-test-" + UUID.randomUUID() + "@example.com")
                .passwordHash("irrelevant-hash")
                .displayName("Evidence Test User")
                .build());

        EvidenceSource source = evidenceSourceRepository.save(EvidenceSource.builder()
                .user(user)
                .sourceType(SourceType.USER_STATEMENT)
                .rawText("Built a REST API with Spring Boot")
                .build());

        float[] embedding = new float[384];
        for (int i = 0; i < embedding.length; i++) {
            embedding[i] = (float) Math.sin(i);
        }

        EvidenceItem saved = evidenceItemRepository.save(EvidenceItem.builder()
                .user(user)
                .evidenceSource(source)
                .claimText("Built a REST API with Spring Boot")
                .category(EvidenceCategory.PROJECT)
                .embedding(embedding)
                .verified(false)
                .build());

        EvidenceItem reloaded = evidenceItemRepository.findById(saved.getId()).orElseThrow();

        assertThat(reloaded.getEmbedding()).hasSize(384);
        for (int i = 0; i < embedding.length; i++) {
            assertThat(reloaded.getEmbedding()[i]).isCloseTo(embedding[i], offset(0.0001f));
        }
        assertThat(reloaded.getCategory()).isEqualTo(EvidenceCategory.PROJECT);
        assertThat(reloaded.getEvidenceSource().getSourceType()).isEqualTo(SourceType.USER_STATEMENT);
    }
}
