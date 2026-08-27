from uuid import uuid4

from app.models.schemas import EvidenceItemInput, HypotheticalClaim
from app.services.counterfactual import score_counterfactual
from tests.fakes import fake_embed


def test_counterfactual_improves_score_when_hypothetical_claim_matches_requirement():
    evidence = [EvidenceItemInput(id=uuid4(), claimText="Java", category="skill", embedding=fake_embed("Java"))]
    requirements = ["Java", "Kubernetes"]

    baseline_score, _ = score_counterfactual(evidence, requirements, [])
    simulated_score, breakdown = score_counterfactual(
        evidence, requirements, [HypotheticalClaim(claimText="Kubernetes", category="skill")]
    )

    assert simulated_score > baseline_score
    kubernetes_result = next(r for r in breakdown if r.requirement == "Kubernetes")
    assert kubernetes_result.matched is True


def test_counterfactual_does_not_mutate_input_evidence_list():
    evidence = [EvidenceItemInput(id=uuid4(), claimText="Java", category="skill", embedding=fake_embed("Java"))]
    original_length = len(evidence)

    score_counterfactual(evidence, ["Java"], [HypotheticalClaim(claimText="Kubernetes", category="skill")])

    assert len(evidence) == original_length
