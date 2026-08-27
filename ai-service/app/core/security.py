from fastapi import Header, HTTPException, status

from app.core.config import get_settings


def verify_internal_token(x_internal_service_token: str | None = Header(default=None)) -> None:
    """
    ai-service is never meant to be reachable from anywhere but core-api. Every route
    depends on this check so a misconfigured network boundary fails closed rather than
    silently accepting unauthenticated requests.
    """
    settings = get_settings()
    if x_internal_service_token != settings.internal_service_token:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid or missing internal service token")
