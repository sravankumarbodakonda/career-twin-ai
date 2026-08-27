import pytest

from tests.fakes import fake_embed


@pytest.fixture(autouse=True)
def fake_embeddings(monkeypatch):
    monkeypatch.setattr("app.services.embeddings.embed", fake_embed)
    monkeypatch.setattr("app.services.embeddings.embed_many", lambda texts: [fake_embed(t) for t in texts])
    monkeypatch.setattr("app.services.claim_extraction.embed_many", lambda texts: [fake_embed(t) for t in texts])
    monkeypatch.setattr("app.services.job_parsing.embed", fake_embed)
    monkeypatch.setattr("app.services.match_scoring.embed", fake_embed)
    monkeypatch.setattr("app.services.counterfactual.embed", fake_embed)
