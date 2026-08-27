package com.careertwin.api.entity;

import com.careertwin.api.entity.enums.SourceType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "evidence_sources")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class EvidenceSource extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "source_type", nullable = false)
    private SourceType sourceType;

    @Column(name = "original_filename")
    private String originalFilename;

    @Column(name = "source_url")
    private String sourceUrl;

    @Column(name = "raw_text", columnDefinition = "text")
    private String rawText;

    @CreationTimestamp
    @Column(name = "ingested_at", nullable = false, updatable = false)
    private OffsetDateTime ingestedAt;
}
