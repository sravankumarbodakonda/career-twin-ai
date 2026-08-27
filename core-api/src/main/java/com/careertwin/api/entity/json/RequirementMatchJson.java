package com.careertwin.api.entity.json;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

/**
 * One row of a job match score's evidence-linked breakdown. Persisted as a JSON array
 * inside job_match_scores.breakdown so every score stays explainable after the fact,
 * not just a single opaque number.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequirementMatchJson {
    private String requirement;
    private boolean matched;
    private List<UUID> matchedEvidenceItemIds;
    private double similarity;
}
