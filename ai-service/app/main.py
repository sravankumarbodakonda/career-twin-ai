from fastapi import FastAPI

from app.routers import parse, resumes, score

app = FastAPI(
    title="career-twin-ai ai-service",
    description="Internal AI/agent service: evidence parsing, match scoring, and resume drafting. Not exposed publicly.",
    version="0.1.0",
)

app.include_router(parse.router)
app.include_router(score.router)
app.include_router(resumes.router)


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok"}
