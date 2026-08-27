import logging

from app.core.config import get_settings
from app.models.schemas import DraftResumeResponse, EvidenceItemInput, ResumeContent, ResumeSection, TargetJobSummary

logger = logging.getLogger(__name__)

_RESUME_TOOL = {
    "name": "return_tailored_resume",
    "description": "Return the drafted resume as structured sections of bullet points.",
    "input_schema": {
        "type": "object",
        "properties": {
            "sections": {
                "type": "array",
                "items": {
                    "type": "object",
                    "properties": {
                        "sectionTitle": {"type": "string"},
                        "bullets": {"type": "array", "items": {"type": "string"}},
                    },
                    "required": ["sectionTitle", "bullets"],
                },
            }
        },
        "required": ["sections"],
    },
}

_SYSTEM_PROMPT = (
    "You are drafting a job seeker's resume content. You may ONLY rephrase, reorder, "
    "and group the claims provided to you. Never invent a skill, project, employer, "
    "metric, or credential that is not explicitly present in the provided claims. If "
    "the provided claims do not cover something the job requires, simply omit it rather "
    "than inventing it. Group bullets into clear sections (for example: Skills, "
    "Projects, Experience, Certifications) and tailor phrasing and ordering to the "
    "target role, without changing the underlying facts."
)

_SECTION_TITLES = {
    "experience": "Experience",
    "project": "Projects",
    "skill": "Skills",
    "certification": "Certifications",
}
_SECTION_ORDER = ("experience", "project", "skill", "certification")


def _draft_with_template(evidence_items: list[EvidenceItemInput]) -> ResumeContent:
    sections: dict[str, list[str]] = {}
    for item in evidence_items:
        sections.setdefault(item.category, []).append(item.claimText)

    return ResumeContent(
        sections=[
            ResumeSection(sectionTitle=_SECTION_TITLES[key], bullets=sections[key])
            for key in _SECTION_ORDER
            if key in sections
        ]
    )


async def _draft_with_claude(
    evidence_items: list[EvidenceItemInput], target_job: TargetJobSummary, api_key: str, model: str
) -> ResumeContent:
    from anthropic import AsyncAnthropic

    client = AsyncAnthropic(api_key=api_key)
    claims_block = "\n".join(f"- [{item.category}] {item.claimText}" for item in evidence_items)
    requirements_block = "\n".join(f"- {req}" for req in target_job.parsedRequirements) or "(none provided)"

    user_message = (
        f"Target role: {target_job.title}"
        + (f" at {target_job.company}" if target_job.company else "")
        + f"\n\nJob requirements:\n{requirements_block}"
        + f"\n\nAvailable evidence-backed claims (the ONLY facts you may use):\n{claims_block}"
    )

    response = await client.messages.create(
        model=model,
        max_tokens=1500,
        system=_SYSTEM_PROMPT,
        messages=[{"role": "user", "content": user_message}],
        tools=[_RESUME_TOOL],
        tool_choice={"type": "tool", "name": _RESUME_TOOL["name"]},
    )

    tool_use_block = next(block for block in response.content if block.type == "tool_use")
    return ResumeContent.model_validate(tool_use_block.input)


async def draft_resume(evidence_items: list[EvidenceItemInput], target_job: TargetJobSummary) -> DraftResumeResponse:
    """
    The hybrid drafting decision lives here: Claude phrases the resume when an API key
    is configured, and a fully deterministic template (verbatim evidence, grouped by
    category) is the fallback — including when Claude errors out. Either path only
    ever draws from evidence_items actually passed in, never anything outside it.
    """
    settings = get_settings()
    if not evidence_items:
        return DraftResumeResponse(generationMode="template", content=ResumeContent(sections=[]))

    if settings.anthropic_api_key:
        try:
            content = await _draft_with_claude(evidence_items, target_job, settings.anthropic_api_key, settings.anthropic_model)
            return DraftResumeResponse(generationMode="llm", content=content)
        except Exception:
            logger.warning("Claude resume drafting failed; falling back to template", exc_info=True)

    return DraftResumeResponse(generationMode="template", content=_draft_with_template(evidence_items))
