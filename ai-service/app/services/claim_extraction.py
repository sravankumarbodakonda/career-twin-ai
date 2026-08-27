import re

from app.models.schemas import EvidenceCategory, ExtractedClaim
from app.services.embeddings import embed_many

# Strips a single leading bullet marker ("- ", "* ", "1. ", "2) ") without eating into
# real content that happens to start with a digit, e.g. "3+ years of experience".
_BULLET_PREFIX = re.compile(r"^\s*(?:[-*•●▪]|\d+[.\)])\s*")
_MIN_CLAIM_LENGTH = 12

_CERTIFICATION_KEYWORDS = ("certified", "certificate", "certification", "license", "credential")
_PROJECT_KEYWORDS = ("built", "developed", "created", "designed", "implemented", "launched", "project")
_EXPERIENCE_KEYWORDS = ("years", "worked", "responsible for", "managed", "led", "role", "engineer at", "intern")


def _contains_keyword(lowered_line: str, keywords: tuple[str, ...]) -> bool:
    # Word-boundary matching, not a bare substring check: a naive `"led" in line`
    # false-positives on words like "knowledge", which would otherwise miscategorize
    # any resume line mentioning it as "experience".
    return any(re.search(rf"\b{re.escape(keyword)}\b", lowered_line) for keyword in keywords)


def _categorize(line: str) -> EvidenceCategory:
    lowered = line.lower()
    if _contains_keyword(lowered, _CERTIFICATION_KEYWORDS):
        return "certification"
    if _contains_keyword(lowered, _PROJECT_KEYWORDS):
        return "project"
    if _contains_keyword(lowered, _EXPERIENCE_KEYWORDS):
        return "experience"
    return "skill"


def _candidate_lines(raw_text: str) -> list[str]:
    lines = []
    for raw_line in raw_text.splitlines():
        line = _BULLET_PREFIX.sub("", raw_line).strip()
        if len(line) >= _MIN_CLAIM_LENGTH:
            lines.append(line)
    return lines


def extract_claims(raw_text: str) -> list[ExtractedClaim]:
    """
    Heuristic, fully local claim extraction: split resume/certificate text into
    candidate lines, keep substantive ones, and categorize each with keyword rules.
    This intentionally does not call an LLM — it keeps evidence ingestion free and
    offline-capable, and it is simple enough that every extracted claim is directly
    traceable to a specific line of the source document, not a paraphrase.
    """
    lines = _candidate_lines(raw_text)
    if not lines:
        return []

    embeddings = embed_many(lines)
    return [
        ExtractedClaim(claimText=line, category=_categorize(line), embedding=embedding)
        for line, embedding in zip(lines, embeddings)
    ]
