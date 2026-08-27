from functools import lru_cache

import numpy as np

from app.core.config import get_settings


@lru_cache
def _get_model():
    # Imported lazily so importing this module (e.g. for unit tests that mock embed())
    # never pays the cost of loading sentence-transformers/torch.
    from sentence_transformers import SentenceTransformer

    settings = get_settings()
    return SentenceTransformer(settings.embedding_model_name)


def embed(text: str) -> list[float]:
    """
    Local, offline embedding — this is what lets career-twin-ai's matching pipeline run
    with zero external API keys. Every embedding used for match scoring goes through
    this single function so the vector space stays consistent across evidence and jobs.
    """
    model = _get_model()
    vector: np.ndarray = model.encode(text, normalize_embeddings=True)
    return vector.astype(float).tolist()


def embed_many(texts: list[str]) -> list[list[float]]:
    if not texts:
        return []
    model = _get_model()
    vectors: np.ndarray = model.encode(texts, normalize_embeddings=True)
    return [v.astype(float).tolist() for v in vectors]


def cosine_similarity(a: list[float], b: list[float]) -> float:
    va, vb = np.array(a), np.array(b)
    denom = np.linalg.norm(va) * np.linalg.norm(vb)
    if denom == 0:
        return 0.0
    return float(np.dot(va, vb) / denom)
