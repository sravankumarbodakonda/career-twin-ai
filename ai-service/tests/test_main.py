from fastapi.testclient import TestClient

from app.core.config import get_settings
from app.main import app

client = TestClient(app)


def test_health_check_requires_no_auth():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json() == {"status": "ok"}


def test_internal_endpoint_rejects_missing_token():
    response = client.post("/internal/parse/resume", json={"rawText": "Built a REST API"})
    assert response.status_code == 401


def test_internal_endpoint_rejects_wrong_token():
    response = client.post(
        "/internal/parse/resume",
        json={"rawText": "Built a REST API"},
        headers={"X-Internal-Service-Token": "wrong-token"},
    )
    assert response.status_code == 401


def test_internal_endpoint_accepts_correct_token():
    token = get_settings().internal_service_token
    response = client.post(
        "/internal/parse/resume",
        json={"rawText": "Built a REST API with Spring Boot"},
        headers={"X-Internal-Service-Token": token},
    )
    assert response.status_code == 200
    assert len(response.json()) == 1
