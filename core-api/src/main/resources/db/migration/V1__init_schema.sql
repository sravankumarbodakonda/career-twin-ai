-- career-twin-ai initial schema
-- Embedding dimension is 384 to match the sentence-transformers "all-MiniLM-L6-v2" model
-- used by ai-service. If the embedding model changes, this dimension must change too.

CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE users (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    display_name    VARCHAR(255) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE evidence_sources (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    source_type         VARCHAR(32) NOT NULL CHECK (source_type IN ('resume', 'github_repo', 'certificate', 'user_statement')),
    original_filename   VARCHAR(512),
    source_url          VARCHAR(1024),
    raw_text            TEXT,
    ingested_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_evidence_sources_user_id ON evidence_sources(user_id);

CREATE TABLE evidence_items (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    evidence_source_id  UUID NOT NULL REFERENCES evidence_sources(id) ON DELETE CASCADE,
    claim_text          TEXT NOT NULL,
    category            VARCHAR(32) NOT NULL CHECK (category IN ('skill', 'project', 'experience', 'certification')),
    embedding           vector(384),
    verified            BOOLEAN NOT NULL DEFAULT false,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_evidence_items_user_id ON evidence_items(user_id);
CREATE INDEX idx_evidence_items_source_id ON evidence_items(evidence_source_id);
CREATE INDEX idx_evidence_items_embedding ON evidence_items USING hnsw (embedding vector_cosine_ops);

CREATE TABLE target_jobs (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id                 UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title                   VARCHAR(255) NOT NULL,
    company                 VARCHAR(255),
    raw_description         TEXT NOT NULL,
    parsed_requirements     JSONB,
    embedding               vector(384),
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_target_jobs_user_id ON target_jobs(user_id);
CREATE INDEX idx_target_jobs_embedding ON target_jobs USING hnsw (embedding vector_cosine_ops);

CREATE TABLE job_match_scores (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    target_job_id           UUID NOT NULL REFERENCES target_jobs(id) ON DELETE CASCADE,
    overall_score           NUMERIC(5,2) NOT NULL,
    breakdown               JSONB NOT NULL,
    is_counterfactual       BOOLEAN NOT NULL DEFAULT false,
    hypothetical_evidence   JSONB,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_job_match_scores_job_id ON job_match_scores(target_job_id);

CREATE TABLE resume_versions (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    target_job_id       UUID NOT NULL REFERENCES target_jobs(id) ON DELETE CASCADE,
    version_number      INTEGER NOT NULL,
    content             JSONB NOT NULL,
    generation_mode     VARCHAR(16) NOT NULL CHECK (generation_mode IN ('llm', 'template')),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (target_job_id, version_number)
);
CREATE INDEX idx_resume_versions_user_id ON resume_versions(user_id);
CREATE INDEX idx_resume_versions_job_id ON resume_versions(target_job_id);

CREATE TABLE application_packages (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    target_job_id       UUID NOT NULL REFERENCES target_jobs(id) ON DELETE CASCADE,
    resume_version_id   UUID NOT NULL REFERENCES resume_versions(id) ON DELETE CASCADE,
    status              VARCHAR(20) NOT NULL DEFAULT 'pending_approval' CHECK (status IN ('pending_approval', 'approved', 'rejected')),
    reviewed_by         UUID REFERENCES users(id),
    reviewed_at         TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_application_packages_user_id ON application_packages(user_id);
CREATE INDEX idx_application_packages_status ON application_packages(status);

-- Append-only by convention: no application-layer UPDATE/DELETE is exposed for this table.
CREATE TABLE audit_log (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID REFERENCES users(id) ON DELETE SET NULL,
    actor           VARCHAR(16) NOT NULL CHECK (actor IN ('user', 'agent')),
    action_type     VARCHAR(64) NOT NULL,
    entity_type     VARCHAR(64) NOT NULL,
    entity_id       UUID,
    details         JSONB,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_audit_log_user_id ON audit_log(user_id);
CREATE INDEX idx_audit_log_created_at ON audit_log(created_at);
