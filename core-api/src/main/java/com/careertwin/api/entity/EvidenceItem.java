package com.careertwin.api.entity;

import com.careertwin.api.entity.converter.PgVectorUserType;
import com.careertwin.api.entity.enums.EvidenceCategory;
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
import org.hibernate.annotations.Type;

@Entity
@Table(name = "evidence_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class EvidenceItem extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evidence_source_id", nullable = false)
    private EvidenceSource evidenceSource;

    @Column(name = "claim_text", nullable = false, columnDefinition = "text")
    private String claimText;

    @Column(name = "category", nullable = false)
    private EvidenceCategory category;

    @Type(PgVectorUserType.class)
    @Column(name = "embedding", columnDefinition = "vector(384)")
    private float[] embedding;

    @Column(nullable = false)
    private boolean verified;
}
