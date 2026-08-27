from fastapi import APIRouter, Depends

from app.core.security import verify_internal_token
from app.models.schemas import ScoreCounterfactualRequest, ScoreMatchRequest, ScoreMatchResponse
from app.services.counterfactual import score_counterfactual
from app.services.match_scoring import score_match

router = APIRouter(prefix="/internal/score", tags=["score"], dependencies=[Depends(verify_internal_token)])


@router.post("/match", response_model=ScoreMatchResponse)
def match(request: ScoreMatchRequest) -> ScoreMatchResponse:
    overall_score, breakdown = score_match(request.evidenceItems, request.parsedRequirements)
    return ScoreMatchResponse(overallScore=overall_score, breakdown=breakdown)


@router.post("/counterfactual", response_model=ScoreMatchResponse)
def counterfactual(request: ScoreCounterfactualRequest) -> ScoreMatchResponse:
    overall_score, breakdown = score_counterfactual(request.evidenceItems, request.parsedRequirements, request.hypotheticalClaims)
    return ScoreMatchResponse(overallScore=overall_score, breakdown=breakdown)
