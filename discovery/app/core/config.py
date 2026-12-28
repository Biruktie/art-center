from functools import lru_cache

from pydantic import Field
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """Runtime settings for the ArtCenter Python discovery component."""

    model_config = SettingsConfigDict(env_file=".env", extra="ignore")

    discovery_internal_token: str = "dev-internal-token-change-me"
    discovery_env: str = "dev"
    max_image_bytes: int = 10 * 1024 * 1024
    max_candidates: int = 500
    trending_window_hours: float = Field(
        default=168.0,
        validation_alias="DISCOVERY_TRENDING_WINDOW_HOURS",
    )
    trending_half_life_hours: float = Field(
        default=48.0,
        validation_alias="DISCOVERY_TRENDING_HALF_LIFE_HOURS",
    )
    popularity_window_days: float = Field(
        default=30.0,
        validation_alias="DISCOVERY_POPULARITY_WINDOW_DAYS",
    )
    max_events_per_actor_entity: int = Field(
        default=3,
        validation_alias="DISCOVERY_MAX_EVENTS_PER_ACTOR_ENTITY",
    )


@lru_cache
def get_settings() -> Settings:
    return Settings()
