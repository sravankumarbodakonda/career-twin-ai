import hashlib


def fake_embed(text: str) -> list[float]:
    """
    Deterministic, dependency-free stand-in for the real sentence-transformers model:
    same text always maps to the same small vector, and different text reliably maps
    to a different one. Both conftest's monkeypatching and any test that needs to build
    an EvidenceItemInput fixture directly must go through this one function, so every
    embedding compared within a test — no matter which code path produced it — shares
    the same vector space.
    """
    digest = hashlib.sha256(text.encode()).digest()[:16]
    return [(b / 255.0) * 2 - 1 for b in digest]
