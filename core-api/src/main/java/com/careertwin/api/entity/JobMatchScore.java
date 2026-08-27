package com.careertwin.api.entity;

import com.careertwin.api.entity.json.HypotheticalClaimJson;
import com.careertwin.api.entity.json.RequirementMatchJson;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "job_match_scores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class JobMatchScore extends CreatedOnlyEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "target_job_id", nullable = false)
    private TargetJob targetJob;

    @Column(name = "overall_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal overallScore;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private List<RequirementMatchJson> breakdown;

    @Column(name = "is_counterfactual", nullable = false)
    private boolean counterfactual;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "hypothetical_evidence", columnDefinition = "jsonb")
    private List<HypotheticalClaimJson> hypotheticalEvidence;
}
