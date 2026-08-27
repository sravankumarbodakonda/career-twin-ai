import re

import httpx

from app.core.config import get_settings

_REPO_URL_PATTERN = re.compile(r"^https://github\.com/(?P<owner>[\w.-]+)/(?P<repo>[\w.-]+)/?$")
_README_MAX_CHARS = 5000


class GithubRepoUnavailableError(Exception):
    """Repo not found, private, or GitHub API rate-limited."""


def _parse_owner_repo(repo_url: str) -> tuple[str, str]:
    match = _REPO_URL_PATTERN.match(repo_url.strip())
    if not match:
        raise GithubRepoUnavailableError(f"'{repo_url}' is not a public GitHub repository URL")
    return match.group("owner"), match.group("repo")


def _auth_headers() -> dict[str, str]:
    settings = get_settings()
    headers = {"Accept": "application/vnd.github+json", "X-GitHub-Api-Version": "2022-11-28"}
    if settings.github_token:
        headers["Authorization"] = f"Bearer {settings.github_token}"
    return headers


async def fetch_repo_raw_text(repo_url: str) -> str:
    """
    Pulls only public, unauthenticated-by-default data from the real GitHub REST API:
    repo metadata, declared languages, and the README. career-twin-ai does not clone
    the repository or read private code — evidence comes from what the repo's own
    public-facing description and documentation claim about it.
    """
    owner, repo = _parse_owner_repo(repo_url)
    headers = _auth_headers()

    async with httpx.AsyncClient(timeout=10.0) as client:
        repo_response = await client.get(f"https://api.github.com/repos/{owner}/{repo}", headers=headers)
        if repo_response.status_code == 404:
            raise GithubRepoUnavailableError(f"Repository '{owner}/{repo}' not found or private")
        if repo_response.status_code == 403:
            raise GithubRepoUnavailableError("GitHub API rate limit exceeded; try again later or set GITHUB_TOKEN")
        repo_response.raise_for_status()
        repo_data = repo_response.json()

        languages_response = await client.get(f"https://api.github.com/repos/{owner}/{repo}/languages", headers=headers)
        languages = list(languages_response.json().keys()) if languages_response.status_code == 200 else []

        readme_text = ""
        readme_response = await client.get(
            f"https://api.github.com/repos/{owner}/{repo}/readme",
            headers={**headers, "Accept": "application/vnd.github.raw+json"},
        )
        if readme_response.status_code == 200:
            readme_text = readme_response.text[:_README_MAX_CHARS]

    lines = [
        f"Repository: {repo_data.get('full_name', f'{owner}/{repo}')}",
        f"Description: {repo_data.get('description') or 'No description provided'}",
        f"Primary language: {repo_data.get('language') or 'Unknown'}",
        f"Languages used: {', '.join(languages) if languages else 'Unknown'}",
        f"Stars: {repo_data.get('stargazers_count', 0)}",
        "",
        "README:",
        readme_text,
    ]
    return "\n".join(lines)
