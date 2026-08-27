from functools import lru_cache

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """
    All configuration is read from environment variables so nothing here is ever
    hardcoded or committed. anthropic_api_key is intentionally optional: resume
    drafting falls back to deterministic templates when it is unset, so this service
    is fully runnable with zero external API keys.
    """

    model_config = SettingsConfigDict(env_file=".env", extra="ignore")

    internal_service_token: str = "change-me-internal-service-shared-secret"
    anthropic_api_key: str | None = None
    anthropic_model: str = "claude-sonnet-5"
    github_token: str | None = None
    embedding_model_name: str = "sentence-transformers/all-MiniLM-L6-v2"
    embedding_dimension: int = 384


@lru_cache
def get_settings() -> Settings:
    return Settings()
