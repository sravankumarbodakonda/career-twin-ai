package com.careertwin.api.entity.json;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Structured resume draft content. Every bullet here must trace back to an evidence_items
 * claim that was actually passed to the drafter — see ai-service's resume_drafting service,
 * which is the only place this structure is produced.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResumeContentJson {
    private List<ResumeSectionJson> sections;
}
