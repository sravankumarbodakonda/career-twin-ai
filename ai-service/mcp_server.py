"""
An MCP (Model Context Protocol) server exposing career-twin-ai's evidence-ingestion
capabilities as tools any MCP-compatible client (e.g. Claude Desktop) can call directly —
separate from the internal REST API core-api uses. Both entrypoints share the same
underlying extraction logic in app/services/, so a claim extracted here is identical to
one extracted through the normal application flow: evidence, not invention.

Run directly (stdio transport, the standard for local MCP clients):
    python mcp_server.py

Example Claude Desktop config entry (claude_desktop_config.json):
    "career-twin-evidence": {
        "command": "/path/to/ai-service/.venv/bin/python",
        "args": ["/path/to/ai-service/mcp_server.py"]
    }
"""

from mcp.server.mcpserver import MCPServer

from app.services.claim_extraction import extract_claims
from app.services.github_ingest import GithubRepoUnavailableError, fetch_repo_raw_text

mcp = MCPServer(
    name="career-twin-evidence",
    instructions=(
        "Tools for building a career-twin-ai Career Evidence Graph: extract verifiable, "
        "evidence-backed claims from a public GitHub repository or from pasted resume or "
        "certificate text. Every returned claim is copied verbatim from the source text — "
        "these tools never invent, embellish, or infer content beyond what is written."
    ),
)


@mcp.tool()
async def ingest_github_repo(repo_url: str) -> dict:
    """Fetch a public GitHub repository's metadata, declared languages, and README, and extract evidence claims from it."""
    try:
        raw_text = await fetch_repo_raw_text(repo_url)
    except GithubRepoUnavailableError as exc:
        return {"error": str(exc)}
    return {
        "rawText": raw_text,
        "claims": [claim.model_dump() for claim in extract_claims(raw_text)],
    }


@mcp.tool()
def extract_claims_from_text(raw_text: str) -> list[dict]:
    """Extract categorized, evidence-backed claims (skill/project/experience/certification) from resume or certificate text."""
    return [claim.model_dump() for claim in extract_claims(raw_text)]


if __name__ == "__main__":
    mcp.run(transport="stdio")
