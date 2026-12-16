from functools import lru_cache

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """Runtime settings for the ArtCenter Python discovery component."""

    model_config = SettingsConfigDict(env_file=".env", extra="ignore")

    discovery_internal_token: str = "dev-internal-token-change-me"
    discovery_env: str = "dev"


@lru_cache
def get_settings() -> Settings:
    return Settings()
