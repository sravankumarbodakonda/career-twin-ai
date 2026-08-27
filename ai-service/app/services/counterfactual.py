from uuid import uuid4

from app.models.schemas import EvidenceItemInput, HypotheticalClaim, RequirementMatch
from app.services.embeddings import embed
from app.services.match_scoring import score_match


def score_counterfactual(
    evidence_items: list[EvidenceItemInput],
    parsed_requirements: list[str],
    hypothetical_claims: list[HypotheticalClaim],
) -> tuple[float, list[RequirementMatch]]:
    """
    Scores as if the hypothetical claims were real evidence, without ever touching the
    caller's actual evidence graph. Hypothetical claims get a freshly generated id purely
    so scoring can reference them in this one response — that id is never persisted as a
    real evidence_items row, which is exactly the point of a counterfactual.
    """
    simulated_items = list(evidence_items) + [
        EvidenceItemInput(id=uuid4(), claimText=claim.claimText, category=claim.category, embedding=embed(claim.claimText))
        for claim in hypothetical_claims
    ]
    return score_match(simulated_items, parsed_requirements)
