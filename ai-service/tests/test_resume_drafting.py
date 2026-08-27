from uuid import uuid4

import pytest

from app.models.schemas import EvidenceItemInput, TargetJobSummary
from app.services.resume_drafting import draft_resume


def _evidence(claim_text: str, category: str) -> EvidenceItemInput:
    return EvidenceItemInput(id=uuid4(), claimText=claim_text, category=category, embedding=[0.0])


@pytest.mark.asyncio
async def test_draft_resume_uses_template_when_no_api_key(monkeypatch):
    monkeypatch.setattr("app.services.resume_drafting.get_settings", lambda: type("S", (), {"anthropic_api_key": None})())

    evidence = [
        _evidence("Built a REST API with Spring Boot", "project"),
        _evidence("Certified AWS Solutions Architect", "certification"),
        _evidence("Proficient in Java and Python", "skill"),
    ]
    target_job = TargetJobSummary(title="Backend Engineer", company="Acme", parsedRequirements=["Java"])

    result = await draft_resume(evidence, target_job)

    assert result.generationMode == "template"
    section_titles = [s.sectionTitle for s in result.content.sections]
    assert section_titles == ["Projects", "Skills", "Certifications"]
    assert "Built a REST API with Spring Boot" in result.content.sections[0].bullets


@pytest.mark.asyncio
async def test_draft_resume_template_never_invents_claims():
    evidence = [_evidence("Proficient in Java", "skill")]
    target_job = TargetJobSummary(title="Backend Engineer", parsedRequirements=["Kubernetes"])

    result = await draft_resume(evidence, target_job)

    all_bullets = [bullet for section in result.content.sections for bullet in section.bullets]
    assert all_bullets == ["Proficient in Java"]
    assert not any("Kubernetes" in bullet for bullet in all_bullets)


@pytest.mark.asyncio
async def test_draft_resume_with_no_evidence_returns_empty_template():
    target_job = TargetJobSummary(title="Backend Engineer", parsedRequirements=[])

    result = await draft_resume([], target_job)

    assert result.generationMode == "template"
    assert result.content.sections == []
