from fastapi import APIRouter, Depends

from app.core.security import verify_internal_token
from app.models.schemas import DraftResumeRequest, DraftResumeResponse
from app.services.resume_drafting import draft_resume

router = APIRouter(prefix="/internal/resumes", tags=["resumes"], dependencies=[Depends(verify_internal_token)])


@router.post("/draft", response_model=DraftResumeResponse)
async def draft(request: DraftResumeRequest) -> DraftResumeResponse:
    return await draft_resume(request.evidenceItems, request.targetJob)
