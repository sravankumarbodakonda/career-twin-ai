# Screenshots Plan — career-twin-ai

Static screenshots for the README/portfolio site, captured from the demo scenarios in `demo-scenarios.md` against a local `docker compose up` stack with `seed-data/` loaded. Each entry lists the exact screen state and the one thing the screenshot needs to make visible.

1. **Login/register screen** — clean, minimal auth UI. Establishes this is a real authenticated multi-page app, not a single demo script.
2. **Career Evidence Graph (dashboard)** — after ingesting the sample resume and a GitHub repo, with a mix of verified/unverified badges visible. Must show the category column and at least one item of each category (skill/project/experience/certification).
3. **Target job with match score breakdown** — the per-requirement table showing matched (green) vs. gap (red) rows with similarity percentages. This is the single most important screenshot: it's the visual proof the score is explainable, not a black box.
4. **Counterfactual simulator, before and after** — one screenshot showing the input form and the resulting current-vs-simulated score comparison with the point delta clearly visible.
5. **Generated resume version** — showing the section/bullet structure and the `generationMode` badge (template or llm).
6. **Application approval queue** — a package in `PENDING_APPROVAL`, and a second screenshot after approval showing the status change and `reviewedAt` timestamp.
7. **Audit log** — a scrollable table showing at least 8–10 chronological entries spanning both `USER` and `AGENT` actor types, to make the audit trail's breadth visible in one frame.
8. **Swagger UI** (`/swagger-ui.html` on core-api) — the full endpoint list, to show the API surface is documented and browsable, not just implied by frontend behavior.

## Capture Notes

- Use a consistent browser window size (1440×900 recommended) across all screenshots for a uniform look in a portfolio grid.
- Use the light theme consistently (the UI does not currently implement a dark mode toggle).
- Redact nothing — all data visible is synthetic (`seed-data/`) or from a public GitHub repository, so there is nothing sensitive to blur.
