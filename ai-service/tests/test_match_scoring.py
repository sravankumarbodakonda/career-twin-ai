from uuid import uuid4

from app.models.schemas import EvidenceItemInput
from app.services.match_scoring import score_match, score_requirement
from tests.fakes import fake_embed


def _evidence(claim_text: str) -> EvidenceItemInput:
    return EvidenceItemInput(id=uuid4(), claimText=claim_text, category="skill", embedding=fake_embed(claim_text))


def test_score_requirement_matches_identical_text_perfectly():
    evidence = _evidence("Spring Boot")
    result = score_requirement("Spring Boot", [evidence])

    assert result.matched is True
    assert result.similarity == 1.0
    assert result.matchedEvidenceItemIds == [evidence.id]


def test_score_requirement_no_evidence_is_never_matched():
    result = score_requirement("Spring Boot", [])

    assert result.matched is False
    assert result.similarity == 0.0
    assert result.matchedEvidenceItemIds == []


def test_score_match_empty_requirements_returns_zero():
    overall_score, breakdown = score_match([_evidence("Java")], [])

    assert overall_score == 0.0
    assert breakdown == []


def test_score_match_averages_per_requirement_similarity():
    evidence = [_evidence("Java"), _evidence("Spring Boot")]
    overall_score, breakdown = score_match(evidence, ["Java", "Spring Boot"])

    assert len(breakdown) == 2
    assert all(r.matched for r in breakdown)
    assert overall_score == 100.0
