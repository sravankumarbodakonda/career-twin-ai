# Database Schema — career-twin-ai

**Engine:** PostgreSQL 16 with the `pgvector` extension.
**Migration tool:** Flyway. The authoritative schema lives at [`core-api/src/main/resources/db/migration/V1__init_schema.sql`](../core-api/src/main/resources/db/migration/V1__init_schema.sql) and runs automatically when `core-api` starts — locally, in Docker Compose, and in Testcontainers-backed integration tests. This document explains and summarizes that migration; the SQL file is the source of truth if the two ever drift.

## Why one database for both the relational graph and the vectors

The Career Evidence Graph is inherently relational (users own evidence sources, which produce evidence items, which link into scores and resume versions) *and* needs semantic similarity search (matching evidence claim text against job requirement text). `pgvector` lets both live in one transactionally consistent database instead of syncing a relational store with a separate vector database — there is no case in this project where evidence and its embedding need to be written independently, so keeping them in the same row removes a whole class of consistency bugs.

## Entity Overview

```
users ──< evidence_sources ──< evidence_items
  │                                   │
  ├──< target_jobs ──< job_match_scores
  │         │
  │         └──< resume_versions ──< application_packages
  │
  └──< audit_log
```

## Tables

### `users`
One row per registered user. `password_hash` is a bcrypt hash — plaintext passwords are never stored or logged. This is a single-tenant-shaped app (each user only ever sees their own data), not a multi-tenant SaaS model — that scope boundary is intentional per the MVP.

### `evidence_sources`
A raw ingested artifact: an uploaded resume file, a connected public GitHub repository, an uploaded certificate, or a manually entered user statement. `raw_text` holds the extracted text before it's broken into individual claims. Keeping the source separate from the claims it produced preserves provenance — every `evidence_item` can always be traced back to exactly what was uploaded and when.

### `evidence_items`
The atomic unit of the Career Evidence Graph: one verifiable claim (e.g., "Built a REST API with Spring Boot and JWT authentication"), tagged by `category`, linked to the `evidence_source` it came from, and carrying a 384-dimension embedding vector used for semantic matching against job requirements. `verified` distinguishes claims the user has explicitly confirmed from ones still pending review — the résumé generator can be configured to only draft from verified claims.

**Embedding dimension coupling:** `vector(384)` matches the output dimension of the `sentence-transformers/all-MiniLM-L6-v2` model used by `ai-service` (see [architecture.md](./architecture.md)). If the embedding model is ever changed to one with a different output dimension, this column (and the matching column on `target_jobs`) must be migrated together with the model change — they are not independently versionable.

### `target_jobs`
A job description the user has saved as a target, with `parsed_requirements` (a structured JSONB breakdown of required skills/experience produced by `ai-service`) and its own embedding for whole-description similarity scoring.

### `job_match_scores`
A scoring run against a `target_job`. `breakdown` is a JSONB structure mapping each parsed requirement to the specific `evidence_item` id(s) that matched it (or `null` if unmatched) — this is what makes the score explainable rather than a single opaque number. `is_counterfactual` + `hypothetical_evidence` distinguish a real score from a "what if I had evidence X" simulation; a counterfactual score is written for the user's own reference but is never conflated with the current real score, and `hypothetical_evidence` never gets promoted into `evidence_items` automatically — a user has to actually add real evidence for the score to change for real.

### `resume_versions`
Every generated resume draft for a given user/job pair, numbered sequentially (`version_number`, unique per `target_job_id`). `generation_mode` records whether a version was drafted via the Claude API or the deterministic template fallback (see the AI-provider decision in [architecture.md](./architecture.md)) — this is itself part of the audit story: a reviewer can always tell which drafting path produced a given version.

### `application_packages`
A resume version bundled for a specific job, sitting in a human-approval queue (`pending_approval` → `approved`/`rejected`). `reviewed_by` and `reviewed_at` are only set once a human actually acts on it. **No code path in this system transitions a package to a "submitted" state or calls any external job board/ATS** — approval is the last state this MVP produces.

### `audit_log`
Append-only (by application-layer convention — no update/delete endpoint is ever exposed for this table) record of every meaningful action: evidence ingested, score computed, resume drafted, package approved/rejected, and so on. `actor` distinguishes an action a human took from one the AI agent took autonomously (e.g., computing a score), which is the detail that makes the audit trail useful for explaining *why* the system produced a given result.

## Indexing Notes

- HNSW indexes (`vector_cosine_ops`) on `evidence_items.embedding` and `target_jobs.embedding` support fast approximate nearest-neighbor search for match scoring at any evidence-graph size beyond toy data.
- Standard B-tree indexes on every `user_id` foreign key enforce the row-level scoping every query needs (a user only ever queries their own rows) and keep those lookups fast.
