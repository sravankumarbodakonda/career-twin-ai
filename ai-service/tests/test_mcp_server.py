import json

import pytest

from mcp_server import mcp


@pytest.mark.asyncio
async def test_lists_both_evidence_tools():
    tools = await mcp.list_tools()
    tool_names = {t.name for t in tools}
    assert tool_names == {"ingest_github_repo", "extract_claims_from_text"}


@pytest.mark.asyncio
async def test_extract_claims_from_text_returns_categorized_claims():
    result = await mcp.call_tool(
        "extract_claims_from_text",
        {"raw_text": "Built a REST API with Spring Boot and JWT authentication"},
    )

    assert result.is_error is False
    claims = result.structured_content["result"]
    assert len(claims) == 1
    assert claims[0]["category"] == "project"
    assert claims[0]["claimText"] == "Built a REST API with Spring Boot and JWT authentication"
    assert len(claims[0]["embedding"]) > 0


@pytest.mark.asyncio
async def test_ingest_github_repo_returns_error_for_invalid_url():
    result = await mcp.call_tool("ingest_github_repo", {"repo_url": "not-a-url"})

    # ingest_github_repo returns a plain dict, which this MCP SDK version doesn't
    # auto-structure the way it does list[dict] — the payload lands as JSON text
    # in the first content block instead of structured_content.
    payload = json.loads(result.content[0].text)
    assert "not a public GitHub repository URL" in payload["error"]
