from uuid import UUID

from app.models.schemas import EvidenceItemInput, RequirementMatch
from app.services.embeddings import cosine_similarity, embed

MATCH_THRESHOLD = 0.5
_TOP_EVIDENCE_MARGIN = 0.05
_MAX_MATCHED_EVIDENCE_IDS = 3


def score_requirement(requirement: str, evidence_items: list[EvidenceItemInput]) -> RequirementMatch:
    if not evidence_items:
        return RequirementMatch(requirement=requirement, matched=False, matchedEvidenceItemIds=[], similarity=0.0)

    requirement_embedding = embed(requirement)
    similarities: list[tuple[UUID, float]] = [
        (item.id, cosine_similarity(requirement_embedding, item.embedding)) for item in evidence_items
    ]
    similarities.sort(key=lambda pair: pair[1], reverse=True)

    best_similarity = similarities[0][1]
    matched_ids = [item_id for item_id, sim in similarities[:_MAX_MATCHED_EVIDENCE_IDS] if sim >= best_similarity - _TOP_EVIDENCE_MARGIN]

    return RequirementMatch(
        requirement=requirement,
        matched=best_similarity >= MATCH_THRESHOLD,
        matchedEvidenceItemIds=matched_ids if best_similarity >= MATCH_THRESHOLD else [],
        similarity=round(best_similarity, 4),
    )


def score_match(evidence_items: list[EvidenceItemInput], parsed_requirements: list[str]) -> tuple[float, list[RequirementMatch]]:
    """
    Every score this system reports is a plain average of per-requirement semantic
    similarity against the caller's own evidence — there is no hidden weighting or
    external signal, so the number is exactly as explainable as its breakdown.
    """
    if not parsed_requirements:
        return 0.0, []

    breakdown = [score_requirement(req, evidence_items) for req in parsed_requirements]
    overall = sum(max(0.0, min(1.0, r.similarity)) for r in breakdown) / len(breakdown) * 100
    return round(overall, 2), breakdown
