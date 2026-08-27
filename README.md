# career-twin-ai

**An evidence-first career intelligence system.** Every claim in a résumé is linked to verifiable proof, job matches are scored against that evidence, and a counterfactual simulator shows how learning or building something new would change your match — before you spend a weekend on it.

> Status: **MVP implemented and verified end-to-end locally** (`docker compose up --build`, walked through register → evidence ingestion → scoring → counterfactual → resume drafting → approval → audit log against a real Postgres/pgvector database and the live public GitHub API). Not deployed anywhere, and nothing here claims real users or production traffic.

Future repository: `github.com/sravankumarbodakonda/career-twin-ai`

---

## The Problem With the Obvious Version of This Product

The "generic" version of this idea is an auto-apply bot: paste a resume, click a button, and it fires off hundreds of applications with an LLM-rewritten resume per posting. That category of tool has three well-documented failure modes:

1. **It invents or exaggerates experience.** LLMs asked to "tailor a resume to this job description" will freely add skills, reword responsibilities into things that didn't happen, or inflate scope — because nothing constrains generation to what's actually true.
2. **It optimizes for volume, not fit.** Auto-apply tools are judged by applications-sent, not match quality, which floods employers with noise and wastes the candidate's own credibility.
3. **It gives no way to answer "what should I actually go learn?"** Existing resume tools score you against one job description at a time with no persistent model of your evidence, so there's no way to ask "how would earning X certification move my match across the 6 roles I actually want?"

## What career-twin-ai Does Differently

**career-twin-ai never generates a claim that isn't backed by evidence, and it never submits an application on its own.** Concretely:

- **Career Evidence Graph, not a résumé blob.** Resumes, GitHub repositories, certifications, and explicitly user-approved statements are parsed into discrete *claims* (e.g., "built a REST API with Spring Boot") each linked to *evidence* (a repo commit, a certificate file, a user attestation). The graph — not free text — is the source of truth.
- **Grounded generation only.** When a tailored resume is drafted, the generation step is constrained to reorder, emphasize, and rephrase existing evidence-backed claims. It cannot introduce a claim that has no corresponding node in the evidence graph. If the evidence graph doesn't support a skill the job wants, the system says so instead of inventing it.
- **Match scoring is explainable.** A job-match percentage always comes with a breakdown of *which* evidence drove the score and which requirements are unmet — not just a single opaque number.
- **Counterfactual simulation.** "If I complete an AWS Solutions Architect cert, how does my match % change across my 5 saved target roles?" is a first-class query against the evidence graph plus a hypothetical evidence node — not a real change until the user actually adds real evidence.
- **Human-in-the-loop by design, not by accident.** The system builds an application package (tailored resume, cover note, linked evidence) and places it in an approval queue. **It does not submit anything to any external job board or employer in the MVP.** This is a deliberate safety and honesty boundary, not a missing feature.
- **Full audit trail.** Every agent action — evidence extraction, score calculation, resume draft, approval, rejection — is recorded with enough detail to reconstruct exactly why the system produced what it produced.

## Who This Is For

- **Primary persona — Ana, a mid-level engineer job hunting.** Wants to stop manually rewriting her resume per posting, wants confidence her tailored resume doesn't overstate anything, and wants a prioritized answer to "what should I learn next?"
- **Secondary persona — a career coach or a recruiter reviewer.** Wants to verify a candidate's tailored resume traces back to real evidence rather than taking it on faith.

## Core Use Cases

1. Import a resume, connect a GitHub account, and upload certifications → the system extracts claims and evidence and builds the Career Evidence Graph.
2. Paste a job description → get a match score with an evidence-linked breakdown of what matched and what's missing.
3. Ask for a tailored, ATS-friendly resume draft for a specific posting — generated only from existing evidence.
4. Run a counterfactual: "If I build a project demonstrating Kafka, how does my match change across my saved target roles?"
5. Assemble an application package and send it to the approval queue for manual review and (manual, off-platform) submission.
6. Browse the audit log: every version of every resume, every score calculation, every agent decision, with timestamps and reasoning.

## MVP Boundaries

**In scope:** evidence graph CRUD and ingestion, job-description match scoring, counterfactual scoring, evidence-constrained resume generation, human-approval application queue, full audit log.

**Explicitly out of scope for the MVP:** auto-submitting applications to any external job board or ATS, scraping job boards at scale, multi-tenant SaaS billing, a browser extension, a mobile app. These are natural "v2" directions, deliberately deferred so the MVP stays honest about what it actually automates.

## Architecture

```
┌────────────────────────────┐
│  React / Next.js frontend   │  Evidence graph view, JD scorer,
│                              │  counterfactual simulator, approval queue
└──────────────┬───────────────┘
               │ REST (OpenAPI)
┌──────────────▼───────────────┐
│  Java Spring Boot core API    │  Auth, Evidence Graph persistence,
│                                │  application package workflow,
│                                │  approval queue state machine, audit log
└──────────────┬───────────────┘
               │ Internal REST
┌──────────────▼───────────────┐
│  Python FastAPI AI/agent svc  │  Resume/GitHub/cert parsing,
│                                │  embedding-based JD matching (pgvector),
│                                │  evidence-constrained resume drafting,
│                                │  counterfactual scoring
└──────────────┬───────────────┘
               │
        ┌──────▼───────┐
        │ PostgreSQL +  │  Evidence graph, jobs, scores,
        │ pgvector      │  resume versions, audit log
        └───────────────┘
```

**Why Spring Boot owns the system of record:** authentication, the evidence graph's relational integrity (claims must always resolve to real evidence rows), the approval workflow state machine, and the audit log all benefit from a strongly-typed, transactional core — and this is the layer the "Java Full Stack Engineer" target role cares most about seeing done well.

**Why Python owns the AI/agent logic:** parsing unstructured resumes/repos, generating embeddings, and running LLM-assisted (but evidence-constrained) drafting are naturally Python's strengths and isolate all LLM interaction behind one internal service boundary that the Java layer calls over REST — never exposed to the public internet directly.

**Why PostgreSQL + pgvector instead of a separate vector database:** the evidence graph is inherently relational (claims, evidence, edges, versions) and also needs semantic similarity search (matching claim text to job requirement text). pgvector keeps both in one transactionally consistent store instead of syncing two databases.

**A real MCP server, not just an "MCP-style" pattern:** `ai-service/mcp_server.py` exposes evidence ingestion (GitHub repo parsing, resume/certificate claim extraction) as actual Model Context Protocol tools, using the official `mcp` Python SDK, runnable via `python mcp_server.py` and connectable from any MCP client (e.g. Claude Desktop). It shares the same underlying extraction logic as the REST API core-api calls, so a claim extracted through MCP is identical to one extracted through the normal application flow. See `docs/architecture.md` for how it's wired and tested.

## Tech Stack

| Layer | Technology |
|---|---|
| Frontend | React / Next.js, TypeScript |
| Core API | Java 21, Spring Boot 3, Spring Security (JWT) |
| AI/Agent service | Python 3.12, FastAPI |
| Database | PostgreSQL 16 + pgvector |
| Evidence connectors | Official `mcp` Python SDK (real MCP server, `ai-service/mcp_server.py`) |
| Containerization | Docker, Docker Compose |
| Cloud target | AWS (ECS/Fargate, RDS for Postgres, S3 for uploaded documents) — AWS-ready, not required to run |
| CI/CD | GitHub Actions |
| Testing | JUnit 5 + Mockito + Testcontainers (Java), pytest (Python), Jest + React Testing Library (frontend) |

## Repository Structure

```
career-twin-ai/
├── frontend/                # Next.js (App Router, TypeScript) app
├── core-api/                # Spring Boot service (system of record)
├── ai-service/              # FastAPI service (parsing, matching, drafting)
│   └── mcp_server.py        # MCP server exposing evidence ingestion as MCP tools
├── seed-data/                # Synthetic resume + sample job postings for demos
├── docs/
│   ├── architecture.md
│   ├── api-contracts/       # OpenAPI specs (core-api + ai-service)
│   ├── database-schema.md
│   ├── security-notes.md
│   ├── screenshots-plan.md
│   └── demo-scenarios.md
├── .github/workflows/        # Per-service CI (build, test, Docker image)
├── docker-compose.yml
├── .env.example
└── README.md
```

## Setup Instructions

```bash
git clone https://github.com/sravankumarbodakonda/career-twin-ai.git
cd career-twin-ai
cp .env.example .env        # fill in local secrets, never commit .env
docker compose up --build
```

- Frontend: `http://localhost:3000`
- Core API (Spring Boot): `http://localhost:8080` (OpenAPI docs at `/swagger-ui.html`)
- AI service (FastAPI): `http://localhost:8000` (docs at `/docs`)

Walk through `docs/demo-scenarios.md` for a scripted end-to-end tour using `seed-data/`.

**Building core-api outside Docker:** use **JDK 21** specifically, not whatever "latest" JDK you may have installed — Lombok 1.18.34 (pinned by Spring Boot 3.3.4) silently fails its annotation processing under JDK 23, producing a wall of "cannot find symbol" errors for every Lombok-generated getter/setter. The Docker build is unaffected (its builder image already pins JDK 21). See `docs/architecture.md` for the full story.

**Running the MCP server:** `cd ai-service && python mcp_server.py` (stdio transport) — see the docstring at the top of that file for a Claude Desktop config example.

## Security Notes (Summary)

- No API keys or secrets committed; all configuration via environment variables and a `.env.example` template with obviously-fake placeholder values.
- JWT-based authentication (BCrypt password hashing) on the core API; every query is scoped to the authenticated caller. The AI service accepts only requests carrying the shared `X-Internal-Service-Token`, never direct public traffic.
- Uploaded documents (resumes, certificates) are validated for type/size and extracted via Apache Tika; a file with no extractable text is rejected rather than silently accepted.
- The application-package approval queue is the only path to an "application-ready" artifact — there is no code path, anywhere, that calls an external job board or ATS.
- Full details in `docs/security-notes.md`, including honestly-stated current limitations.

## Testing Strategy (Summary)

- **core-api**: JUnit 5 + Mockito unit tests per service, plus a Testcontainers integration test that runs the real Flyway migration and round-trips a vector embedding through the custom pgvector Hibernate type against a real PostgreSQL container.
- **ai-service**: pytest with the embedding model mocked via an autouse fixture — the suite is fully hermetic (no model download, no live API calls) and runs in under a second, including tests for the MCP server tools.
- **frontend**: Jest + React Testing Library for the components with real interactive logic.
- All three run in CI (`.github/workflows/`) on every push/PR, including a Docker image build.

## Demo Scenarios

See `docs/demo-scenarios.md` for the full scripted walkthrough. In short: build an evidence graph from `seed-data/sample-resume.txt` and a real public GitHub repo → paste a sample job posting and review the explainable match score → run a counterfactual → generate an evidence-constrained resume → queue and approve an application package → review the full audit trail.

## What This Project Demonstrates

Java/Spring Boot API design and auth, Python/FastAPI AI service design, PostgreSQL + pgvector schema design (including a custom Hibernate type), REST contract design between two backend languages, a real MCP server implementation, React/Next.js frontend engineering, agentic AI workflow design with human-approval gates, Docker/AWS-ready deployment, and a disciplined automated testing strategy across all three layers — plus debugging and fixing real integration issues (a Lombok/JDK version incompatibility, an HTTP/2-vs-HTTP/1.1 protocol mismatch, an oversized ML container image, and a Hibernate flush-timing bug) rather than only writing code that happened to work on the first try.
