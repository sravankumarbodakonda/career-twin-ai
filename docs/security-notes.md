# Security Notes — career-twin-ai

## Secrets and Configuration

- No API keys, passwords, or tokens are committed anywhere in this repository. `.env.example` documents every required variable with clearly fake placeholder values; a real `.env` is gitignored.
- `ANTHROPIC_API_KEY` and `GITHUB_TOKEN` are both optional. The application is fully functional with neither set — embeddings and match scoring run entirely locally, resume drafting falls back to a deterministic template, and GitHub evidence ingestion works unauthenticated (at the public API's lower rate limit).
- `JWT_SECRET` and `INTERNAL_SERVICE_TOKEN` ship in `.env.example` with obviously-fake placeholder values (`change-me-...`) specifically so nobody mistakes them for real secrets or accidentally deploys with them unchanged.

## Authentication and Authorization

- Passwords are hashed with BCrypt (`spring-boot-starter-security`'s `BCryptPasswordEncoder`) before storage; the plaintext password is never logged or persisted.
- Authentication is stateless JWT (HS256, `io.jsonwebtoken`), carried as a `Bearer` token. `JwtAuthenticationFilter` validates the token and resolves the current user on every request; `SecurityConfig` requires authentication on every route except `/api/auth/**`, `/swagger-ui/**`, `/v3/api-docs/**`, and the health check.
- Every query in every service is scoped to the authenticated caller's own `userId` (see `CurrentUser.id()`, used in every controller). There is no endpoint that returns another user's evidence, jobs, resumes, or audit log — this was verified by construction (every repository method used for reads takes `userId` as a parameter) rather than by a separate authorization-check layer.

## The ai-service Boundary

- `ai-service` is never exposed to the public internet or called directly by the frontend. Every route requires the `X-Internal-Service-Token` header (`app/core/security.py`'s `verify_internal_token` dependency, applied to every router) to match the shared `INTERNAL_SERVICE_TOKEN` — a request without it gets a 401 before touching any application logic.
- In the Docker Compose network, `ai-service` has no published port mapping to the host by default beyond what's needed for local development convenience; in a real deployment, it would sit on a private subnet with no route from outside the VPC at all, with the shared-token check as defense in depth rather than the only boundary.

## CORS

- `SecurityConfig` registers an explicit CORS policy — only origins listed in `CORS_ALLOWED_ORIGINS` (a comma-separated env var, defaulting to `http://localhost:3000,http://localhost:3001` for local dev) may call the API from a browser. This is not a wildcard (`*`) policy; a production deployment would set this to the actual deployed frontend origin only.

## SQL and Injection Safety

- All database access goes through Spring Data JPA repository methods or JPQL derived queries — there is no string-concatenated SQL anywhere in `core-api`.
- Flyway migrations are version-controlled, checked-in `.sql` files (`core-api/src/main/resources/db/migration/`), never generated or executed dynamically at runtime beyond Flyway's own startup migration step.

## File Upload Handling

- Resume and certificate uploads are capped at 10MB (`spring.servlet.multipart.max-file-size`), extracted via Apache Tika, and never executed or interpreted as anything other than text to parse.
- A file with no extractable text (e.g., a scanned image with no text layer) is rejected with a 422 rather than silently accepted — this also means career-twin-ai never attempts to interpret arbitrary binary content beyond what Tika's well-established parsers explicitly support.

## Human-in-the-Loop Boundaries (Security as Product Design)

- **No code path in this system calls, or is designed to call, any external job board, ATS, or employer system.** `ApplicationPackageService` only ever transitions a package between `pending_approval`, `approved`, and `rejected` — there is no `submitted` state and no outbound HTTP client configured for any such integration. This is documented here as a security boundary, not just a product one: it means a compromised or misbehaving instance of this application has no mechanism to take an external action on a user's behalf.
- A counterfactual simulation's hypothetical evidence is never written to the real `evidence_items` table — it only ever appears in the `job_match_scores.hypothetical_evidence` JSONB column of the specific `is_counterfactual = true` row it produced, which keeps a clear, auditable line between what a user actually has evidence for and what they were simulating.

## Known Limitations (Honestly Stated)

- The internal-service-token check is a shared static secret, not mutual TLS. For the AWS-ready deployment target, the intended hardening step is running `ai-service` in a private subnet with a security group that only allows inbound traffic from `core-api`'s security group, making the shared token a second layer rather than the only one.
- Rate limiting is not implemented at the application layer for auth endpoints (`/api/auth/register`, `/api/auth/login`); in a real deployment this would sit at the load balancer / API gateway layer (e.g., AWS WAF rate-based rules) rather than in application code.
- There is no email verification or password reset flow — registration is immediate and self-serve, which is appropriate for a single-tenant portfolio demo but would need to change before this could be considered production-ready for real users.
