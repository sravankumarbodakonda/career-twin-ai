# Demo Scenarios — career-twin-ai

A scripted walkthrough for an interview or portfolio demo, runnable end-to-end in under 10 minutes against a local `docker compose up` stack. All data used is synthetic (`seed-data/`) or drawn from a real public source (the GitHub connector, against any public repo).

## Setup

```bash
docker compose up --build
```

Wait for `core-api` to report healthy (`docker compose ps`), then open `http://localhost:3000`.

## Scenario 1 — Build the Career Evidence Graph

1. Register a new account.
2. On the dashboard, click **"Or load sample resume"** for a one-click evidence graph populated from `seed-data/sample-resume.txt` — or use the file picker to upload your own resume/that same file, if you'd rather show the real upload flow to an interviewer.
3. Connect a real public GitHub repository (your own, or `https://github.com/octocat/Hello-World` as a fallback) via the GitHub field.
4. Point out: every extracted item shows its category and an "Unverified" badge — nothing is used for resume drafting until explicitly marked verified.
5. Mark 4–5 of the strongest, most relevant items verified.

**Talking point:** the evidence graph is the single source of truth for everything downstream — nothing else in the app can introduce a claim that doesn't originate here.

## Scenario 2 — Evidence-Linked Job Match Scoring

1. Go to Target Jobs → click **"Backend Engineer — Acme Payments"** under "Try a sample job posting" (this creates the job and jumps straight to its score), or paste `seed-data/sample-job-posting-backend-engineer.txt` into the manual form to show that flow instead.
2. Point out the parsed requirements list (each one independently scored) and the per-requirement similarity breakdown — not a single opaque percentage.
3. Note which requirements matched (and which specific evidence item matched them) versus which are gaps.

**Talking point:** the score is a plain average of real semantic similarity between your own evidence and the job's actual stated requirements — there's no hidden weighting, and every number traces back to a specific evidence item.

## Scenario 3 — Counterfactual Simulator

1. On the same job, use the counterfactual form: "Completed a Kubernetes certification" (category: certification).
2. Show the current score vs. simulated score and the point delta.
3. Repeat with something clearly irrelevant (e.g., "Proficient in watercolor painting") to show the score barely moves — demonstrating the scoring is genuinely semantic, not just "any new evidence helps."

**Talking point:** this answers "what should I actually go learn?" with a number instead of a guess, and it never touches real evidence — it's a pure simulation.

## Scenario 4 — Evidence-Constrained Resume Drafting

1. Click "Generate new version" on the job.
2. Show the drafted sections — every bullet should be traceable back to a verified evidence item's exact claim text (with `ANTHROPIC_API_KEY` unset, generation mode will show `template` and bullets will be verbatim; with a key set, `llm` mode shows Claude's rephrasing, still evidence-constrained).
3. Generate a second version after verifying one more evidence item, and diff the two versions.

**Talking point:** point out the `generationMode` field — this is a system that's honest about which path produced a given resume, which matters both for the audit trail and for trust.

## Scenario 5 — Human-Approval Application Queue

1. Queue the generated resume version as an application package.
2. Go to Applications, show it sitting in `PENDING_APPROVAL`.
3. Approve it.

**Talking point:** there is no "submit" button anywhere in this system that reaches an external job board — approval is the last state this MVP produces, by design, not by omission.

## Scenario 6 — Audit Log

1. Open the Audit Log page and scroll through the full session: registration, evidence ingestion, verification, job save, score computation, counterfactual run, resume draft, application queue, approval — in order, each tagged `USER` or `AGENT`.

**Talking point:** every agent action is distinguishable from every human decision, which is the actual mechanism behind "explainable AI" here — not a marketing claim, a literal queryable table.

## Optional: Second Target Job for Contrast

Paste `seed-data/sample-job-posting-ai-engineer.txt` as a second job and compare its score/breakdown against the first — useful for showing how the same evidence graph scores very differently against a role with a different requirement mix (e.g., RAG/LangChain requirements the sample resume doesn't cover at all).
