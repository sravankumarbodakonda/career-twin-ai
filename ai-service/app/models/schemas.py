from typing import Literal
from uuid import UUID

from pydantic import BaseModel

EvidenceCategory = Literal["skill", "project", "experience", "certification"]


class ExtractedClaim(BaseModel):
    claimText: str
    category: EvidenceCategory
    embedding: list[float]


class ParseTextRequest(BaseModel):
    rawText: str


class ParseGithubRequest(BaseModel):
    repoUrl: str


class ParseGithubResponse(BaseModel):
    rawText: str
    claims: list[ExtractedClaim]


class ParseJobDescriptionRequest(BaseModel):
    rawDescription: str


class ParseJobDescriptionResponse(BaseModel):
    parsedRequirements: list[str]
    embedding: list[float]


class EvidenceItemInput(BaseModel):
    id: UUID
    claimText: str
    category: EvidenceCategory
    embedding: list[float]


class HypotheticalClaim(BaseModel):
    claimText: str
    category: EvidenceCategory


class ScoreMatchRequest(BaseModel):
    evidenceItems: list[EvidenceItemInput]
    parsedRequirements: list[str]


class ScoreCounterfactualRequest(ScoreMatchRequest):
    hypotheticalClaims: list[HypotheticalClaim]


class RequirementMatch(BaseModel):
    requirement: str
    matched: bool
    matchedEvidenceItemIds: list[UUID]
    similarity: float


class ScoreMatchResponse(BaseModel):
    overallScore: float
    breakdown: list[RequirementMatch]


class TargetJobSummary(BaseModel):
    title: str
    company: str | None = None
    parsedRequirements: list[str]


class DraftResumeRequest(BaseModel):
    evidenceItems: list[EvidenceItemInput]
    targetJob: TargetJobSummary


class ResumeSection(BaseModel):
    sectionTitle: str
    bullets: list[str]


class ResumeContent(BaseModel):
    sections: list[ResumeSection]


class DraftResumeResponse(BaseModel):
    generationMode: Literal["llm", "template"]
    content: ResumeContent
