package com.careertwin.api.entity.json;

import com.careertwin.api.entity.enums.EvidenceCategory;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A hypothetical, not-yet-real claim supplied to the counterfactual simulator. Persisted
 * for reference on the resulting job_match_scores row, but never promoted into a real
 * evidence_items row automatically — a user has to add real evidence for the score to
 * change for real.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HypotheticalClaimJson {
    private String claimText;
    private EvidenceCategory category;
}
