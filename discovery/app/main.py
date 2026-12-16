from fastapi import FastAPI

from app.api.routes import router

app = FastAPI(
    title="ArtCenter Discovery Service",
    version="0.1.0",
    description="Specialized recommendation and visual similarity component (ART-106).",
)
app.include_router(router)
