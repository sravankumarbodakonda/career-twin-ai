import pytest

from app.services.github_ingest import GithubRepoUnavailableError, _parse_owner_repo, fetch_repo_raw_text


def test_parse_owner_repo_valid_url():
    owner, repo = _parse_owner_repo("https://github.com/octocat/Hello-World")
    assert (owner, repo) == ("octocat", "Hello-World")


def test_parse_owner_repo_rejects_invalid_url():
    with pytest.raises(GithubRepoUnavailableError):
        _parse_owner_repo("not-a-url")


class _FakeResponse:
    def __init__(self, status_code, json_data=None, text=""):
        self.status_code = status_code
        self._json_data = json_data or {}
        self.text = text

    def json(self):
        return self._json_data

    def raise_for_status(self):
        pass


class _FakeAsyncClient:
    def __init__(self, *args, **kwargs):
        pass

    async def __aenter__(self):
        return self

    async def __aexit__(self, *args):
        return False

    async def get(self, url, headers=None):
        if url.endswith("/languages"):
            return _FakeResponse(200, json_data={"Python": 1000, "Java": 500})
        if url.endswith("/readme"):
            return _FakeResponse(200, text="# Hello World\nA sample repo.")
        return _FakeResponse(
            200,
            json_data={
                "full_name": "octocat/Hello-World",
                "description": "My first repository",
                "language": "Python",
                "stargazers_count": 42,
            },
        )


@pytest.mark.asyncio
async def test_fetch_repo_raw_text_builds_summary(monkeypatch):
    monkeypatch.setattr("app.services.github_ingest.httpx.AsyncClient", _FakeAsyncClient)

    raw_text = await fetch_repo_raw_text("https://github.com/octocat/Hello-World")

    assert "octocat/Hello-World" in raw_text
    assert "My first repository" in raw_text
    assert "Python" in raw_text
    assert "Hello World" in raw_text


@pytest.mark.asyncio
async def test_fetch_repo_raw_text_raises_for_missing_repo(monkeypatch):
    class _NotFoundClient(_FakeAsyncClient):
        async def get(self, url, headers=None):
            return _FakeResponse(404)

    monkeypatch.setattr("app.services.github_ingest.httpx.AsyncClient", _NotFoundClient)

    with pytest.raises(GithubRepoUnavailableError):
        await fetch_repo_raw_text("https://github.com/octocat/does-not-exist")
