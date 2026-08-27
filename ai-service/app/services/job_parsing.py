from app.services.claim_extraction import _candidate_lines
from app.services.embeddings import embed


def _looks_like_section_header(line: str) -> bool:
    return line.endswith(":") and len(line) <= 40


def parse_requirements(raw_description: str) -> list[str]:
    """
    Same local-heuristic philosophy as claim extraction: split the job description into
    substantive lines and drop obvious section headers ("Requirements:", "About us:").
    Each surviving line becomes one discrete, independently-scorable requirement.
    """
    candidates = _candidate_lines(raw_description)
    return [line for line in candidates if not _looks_like_section_header(line)]


def parse_job_description(raw_description: str) -> tuple[list[str], list[float]]:
    requirements = parse_requirements(raw_description)
    whole_description_embedding = embed(raw_description)
    return requirements, whole_description_embedding
