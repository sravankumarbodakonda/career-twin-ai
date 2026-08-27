# Architecture — career-twin-ai

This document explains how career-twin-ai is put together and, more importantly, *why* — the goal is that every design choice here is something Sravan can defend and explain unprompted in an interview, not just something that happened to work.

## System Overview

```
┌─────────────────────────────┐
│  React / Next.js frontend     │  Auth pages, evidence graph, job scoring,
│  (App Router, TypeScript)     │  counterfactual simulator, resume viewer,
│                                │  approval queue, audit log
└──────────────┬────────────────┘
               │ REST (JWT bearer auth)
┌──────────────▼────────────────┐
│  Java 21 / Spring Boot 3       │  System of record: auth, Career Evidence
│  core-api                      │  Graph, workflow, audit log. Owns every
│                                 │  database write.
└──────────────┬────────────────┘
               │ Internal REST (X-Internal-Service-Token header)
┌──────────────▼────────────────┐
│  Python 3.12 / FastAPI          │  Stateless: evidence parsing, embeddings,
│  ai-service                     │  match scoring, counterfactual scoring,
│                                  │  resume drafting. No direct DB access.
└─────────────────────────────────┘
               │
        ┌──────▼───────┐
        │ PostgreSQL 16  │  All persistent state, including pgvector
        │ + pgvector     │  embedding columns for semantic matching.
        └────────────────┘
```

**Why Java sits in front of Python, not the reverse:** core-api owns authentication, the evidence graph's relational integrity, the approval workflow, and the audit trail — the parts of the system that must be transactionally consistent and are the natural home for the "Java Full Stack Engineer" skill set this project demonstrates. ai-service is a specialized internal capability, called only over the private Docker network, never exposed to the frontend or the public internet directly.

**Why ai-service is stateless (no database connection of its own):** every request to ai-service carries everything it needs — evidence items with their embeddings, parsed requirements, hypothetical claims — in the request body. This keeps ai-service trivially horizontally scalable and testable (every unit test in `ai-service/tests/` runs with zero database and zero real embedding model, via the `fake_embed` fixture in `tests/conftest.py`), and it means core-api remains the single source of truth for what's actually persisted.

## The Career Evidence Graph

The core data model (`docs/database-schema.md` has full detail) is a graph of `evidence_sources` (a resume, a GitHub repo, a certificate) each producing `evidence_items` (discrete, atomic claims like "Built a REST API with Spring Boot"). Every claim carries a 384-dimension embedding vector (matching the `sentence-transformers/all-MiniLM-L6-v2` model) stored in a native PostgreSQL `vector(384)` column via `pgvector`.

**Why a custom Hibernate `UserType` for the vector column** (`PgVectorUserType`, in `core-api/src/main/java/.../entity/converter/`): Spring Data JPA has no built-in mapping for pgvector's `vector` type. The `com.pgvector:pgvector` Java client provides a `PGvector` class (itself a subclass of the PostgreSQL JDBC driver's `PGobject`) that handles the wire-format conversion; `PgVectorUserType` bridges that into Hibernate 6's `UserType<float[]>` interface so entities can just declare `private float[] embedding` and everything else — reading, writing, the HNSW index — works transparently. One real consequence of this: `org.postgresql:postgresql` had to be a **compile**-scope dependency, not the usual runtime-only, because `PgVectorUserType` references `PGvector`, which extends the driver's `PGobject` class directly — javac needs that supertype resolvable at compile time, not just at runtime.

**Why match scoring is brute-force in ai-service rather than an SQL-side ANN query:** at the scale a single user's evidence graph reaches (tens to low hundreds of items), computing cosine similarity between every requirement and every evidence item in Python/numpy is fast and simple. The pgvector column and its HNSW index are still genuinely useful infrastructure — they make it a schema-compatible, no-migration change to move to a `SELECT ... ORDER BY embedding <=> :query LIMIT k` query if evidence graphs ever needed to scale far beyond one user's own claims (e.g., cross-user search). At current scale, adding that now would be complexity without a corresponding benefit.

## The Hybrid AI Provider Decision

This was the one deliberate fork in the design (see the plan discussion at the start of implementation): should the AI service require an LLM API key at all?

- **Embeddings are always local** (`sentence-transformers/all-MiniLM-L6-v2`, run via `ai-service/app/services/embeddings.py`). This means job-match scoring, the counterfactual simulator, and evidence claim extraction all work with **zero external API keys and zero network dependency** beyond the GitHub evidence connector.
- **Resume drafting is pluggable**: if `ANTHROPIC_API_KEY` is set, `ai-service/app/services/resume_drafting.py` calls Claude (via a forced tool-use call, so the response is always structured JSON, never free text to parse) to phrase the evidence into resume bullets. If the key is unset, or if the Claude call fails for any reason, it falls back to a deterministic template that just groups each evidence claim's verbatim text into a section by category.
- **Either path is evidence-constrained**: the LLM prompt explicitly instructs Claude to only rephrase/reorder the provided claims and never introduce a new one; the template path can't invent anything since it only ever emits the claim text it was given. This is the actual enforcement mechanism behind career-twin-ai's core promise — not a UI disclaimer, but a hard constraint on what data reaches the generation step in the first place.

## Evidence Ingestion

Three sources, three different extraction strategies:

1. **Resume/certificate upload** — core-api extracts raw text using **Apache Tika** (`TextExtractionService`), which handles PDF and DOCX. If a file has no extractable text layer (e.g., a scanned image with no OCR), the upload fails loudly with a 422 rather than silently producing empty evidence. This is a deliberate scope boundary: career-twin-ai does not do OCR on scanned documents — that is `policy-twin-ai`'s differentiator, not this project's.
2. **GitHub repository** — `ai-service/app/services/github_ingest.py` calls the real, public GitHub REST API (repo metadata, declared languages, README) — unauthenticated by default, with an optional `GITHUB_TOKEN` to raise rate limits. No repository is cloned; only what the repo's own public-facing description and README claim about it becomes evidence.
3. Both paths converge on the same **heuristic claim extractor** (`ai-service/app/services/claim_extraction.py`): split text into substantive lines, categorize each with word-boundary keyword matching (not naive substring matching — an earlier version of this heuristic miscategorized "Working knowledge of React..." as *experience* because the substring `"led"` matched inside `"knowledge"`; fixed by switching to `\b`-anchored regex matching). This is intentionally simple rather than LLM-based: it keeps evidence ingestion fully free and offline-capable, and every extracted claim is directly traceable to one specific line of the source document rather than a paraphrase an LLM produced.

## Real Integration Issues Found and Fixed While Building This

Documented here deliberately, because being able to explain a bug you found and fixed — not just describe the intended design — is exactly what an interviewer is trying to assess.

- **JDK version pinned to 21, not "latest."** Lombok 1.18.34 (the version Spring Boot 3.3.4's dependency management pins) silently fails to run its annotation processor under JDK 23 — no error, just missing generated getters/setters/constructors, surfacing as a wall of "cannot find symbol" compile errors. Building with JDK 21 (installed via `brew install openjdk@21`) resolves it completely. `core-api/Dockerfile`'s builder stage already pins `maven:3.9-eclipse-temurin-21`, so this only matters for local builds outside Docker — documented here and in the setup instructions so it doesn't cost anyone else the same debugging time.
- **RestClient pinned to HTTP/1.1.** Spring's `RestClient`, when backed by the JDK's built-in `HttpClient` (the default when no other HTTP client library is on the classpath), attempts an HTTP/2 cleartext upgrade by default. Uvicorn (ai-service's ASGI server) only speaks HTTP/1.1 and rejects the upgrade attempt outright, failing every core-api → ai-service call with a 502 and a cryptic "Invalid HTTP request received" on the Python side. Fixed in `AiServiceClientConfig` by explicitly building the `HttpClient` with `.version(HttpClient.Version.HTTP_1_1)`.
- **CPU-only PyTorch in the ai-service image.** A plain `pip install sentence-transformers` pulls PyTorch's default Linux wheel, which bundles the full CUDA/NVIDIA toolkit — multiple gigabytes that are pure waste on any CPU-only deployment target (local Docker Desktop, AWS Fargate, most anywhere this service would actually run). The Dockerfile now installs the CPU-only PyTorch wheel first (`--index-url https://download.pytorch.org/whl/cpu`) before the rest of `requirements.txt`, cutting the image from several GB down to under 2GB.
- **CORS was missing entirely, so the browser silently blocked every frontend request.** Every backend integration test up to this point went through `curl` or a direct HTTP client — neither enforces the browser's same-origin policy, so this gap wasn't visible until the actual Next.js frontend (on `localhost:3001`) tried to call core-api (on `localhost:8080`) from a real browser tab and every request failed with no server-side error logged at all (the browser blocks it client-side before showing a response). Fixed by adding a `CorsConfigurationSource` to `SecurityConfig`, with allowed origins read from `CORS_ALLOWED_ORIGINS` (defaulting to the two ports the frontend might run on locally). The lesson generalizes: testing an API with `curl`/Postman proves the server works, but never proves the browser will actually let your own frontend talk to it.
- **`@CreationTimestamp` fields read back `null` immediately after `save()`.** Hibernate only populates `@CreationTimestamp`/`@UpdateTimestamp` fields at actual SQL flush time, and Spring's `@Transactional` methods don't flush until commit — so building a response DTO from a freshly-saved entity, inside the same transaction, saw `createdAt: null`. Every "create and immediately return" service method (`JobService`, `EvidenceService`, `ResumeService`, `ApplicationPackageService`) now calls `saveAndFlush(...)` (or an explicit `.flush()` after a batch) at exactly the point where the response is about to be built.

## Testing Strategy

- **core-api**: JUnit 5 + Mockito unit tests for every service (`AuthServiceTest`, `EvidenceServiceTest`, `JobServiceTest`, `ResumeServiceTest`, `ApplicationPackageServiceTest`), plus a Testcontainers-backed integration test (`EvidenceItemPersistenceIT`) that runs the real Flyway migration against a real `pgvector/pgvector:pg16` container and round-trips a `float[]` through the custom Hibernate `UserType` — this is the one test that actually proves the pgvector integration works end to end, not just that the Java compiles.
- **ai-service**: pytest, with every embedding call mocked via an autouse fixture (`tests/conftest.py`) so the suite never downloads the real model or calls the live GitHub/Anthropic APIs — fully hermetic, runs in well under a second. `tests/test_mcp_server.py` calls the MCP tools through the real SDK's `mcp.list_tools()`/`mcp.call_tool()`, not just the underlying Python functions directly, so it actually exercises the MCP protocol layer.
- **frontend**: Jest + React Testing Library for the two components with real interactive logic worth covering (`ScoreBreakdown`, `EvidenceList`); most other components are thin composition and are exercised via the manual demo script instead of unit tests, which is a deliberate coverage trade-off, not an oversight.
