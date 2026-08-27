from fastapi import APIRouter, Depends, HTTPException, status

from app.core.security import verify_internal_token
from app.models.schemas import (
    ExtractedClaim,
    ParseGithubRequest,
    ParseGithubResponse,
    ParseJobDescriptionRequest,
    ParseJobDescriptionResponse,
    ParseTextRequest,
)
from app.services.claim_extraction import extract_claims
from app.services.github_ingest import GithubRepoUnavailableError, fetch_repo_raw_text
from app.services.job_parsing import parse_job_description

router = APIRouter(prefix="/internal/parse", tags=["parse"], dependencies=[Depends(verify_internal_token)])


@router.post("/resume", response_model=list[ExtractedClaim])
def parse_resume(request: ParseTextRequest) -> list[ExtractedClaim]:
    return extract_claims(request.rawText)


@router.post("/certificate", response_model=list[ExtractedClaim])
def parse_certificate(request: ParseTextRequest) -> list[ExtractedClaim]:
    return extract_claims(request.rawText)


@router.post("/github", response_model=ParseGithubResponse)
async def parse_github(request: ParseGithubRequest) -> ParseGithubResponse:
    try:
        raw_text = await fetch_repo_raw_text(request.repoUrl)
    except GithubRepoUnavailableError as exc:
        raise HTTPException(status_code=status.HTTP_422_UNPROCESSABLE_ENTITY, detail=str(exc)) from exc
    return ParseGithubResponse(rawText=raw_text, claims=extract_claims(raw_text))


@router.post("/job-description", response_model=ParseJobDescriptionResponse)
def parse_job_description_route(request: ParseJobDescriptionRequest) -> ParseJobDescriptionResponse:
    requirements, embedding = parse_job_description(request.rawDescription)
    return ParseJobDescriptionResponse(parsedRequirements=requirements, embedding=embedding)
