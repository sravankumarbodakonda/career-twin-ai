"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, useState, type FormEvent } from "react";
import { RequireAuth } from "@/components/RequireAuth";
import { api, ApiError } from "@/lib/api-client";
import { SAMPLE_JOB_POSTINGS } from "@/lib/sample-data";
import { useToast } from "@/lib/toast-context";
import type { TargetJob } from "@/lib/types";

function JobsContent() {
  const router = useRouter();
  const { showToast } = useToast();
  const [jobs, setJobs] = useState<TargetJob[]>([]);
  const [title, setTitle] = useState("");
  const [company, setCompany] = useState("");
  const [rawDescription, setRawDescription] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [loadingSampleKey, setLoadingSampleKey] = useState<string | null>(null);

  function refresh() {
    api.listJobs().then(setJobs);
  }

  useEffect(refresh, []);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    setIsSubmitting(true);
    try {
      await api.createJob(title, company || null, rawDescription);
      setTitle("");
      setCompany("");
      setRawDescription("");
      refresh();
      showToast(`"${title}" saved. Open it to see the match score.`, "success");
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not save this job. Please try again.");
    } finally {
      setIsSubmitting(false);
    }
  }

  async function handleTrySample(sample: (typeof SAMPLE_JOB_POSTINGS)[number]) {
    setError(null);
    setLoadingSampleKey(sample.key);
    try {
      const job = await api.createJob(sample.title, sample.company, sample.rawDescription);
      router.push(`/jobs/${job.id}`);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not load this sample job. Please try again.");
    } finally {
      setLoadingSampleKey(null);
    }
  }

  return (
    <div className="container">
      <h1>Target Jobs</h1>

      <div className="card">
        <h3>Try a sample job posting</h3>
        <p className="muted">
          Creates the job and takes you straight to its match score against your evidence graph.
        </p>
        <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
          {SAMPLE_JOB_POSTINGS.map((sample) => (
            <button
              key={sample.key}
              className="button secondary"
              onClick={() => handleTrySample(sample)}
              disabled={loadingSampleKey !== null}
            >
              {loadingSampleKey === sample.key ? "Loading..." : sample.label}
            </button>
          ))}
        </div>
      </div>

      <form className="card" onSubmit={handleSubmit}>
        <h3>Add a target job</h3>
        <div className="form-field">
          <label htmlFor="job-title">Title</label>
          <input id="job-title" className="input" required value={title} onChange={(e) => setTitle(e.target.value)} />
        </div>
        <div className="form-field">
          <label htmlFor="job-company">Company (optional)</label>
          <input id="job-company" className="input" value={company} onChange={(e) => setCompany(e.target.value)} />
        </div>
        <div className="form-field">
          <label htmlFor="job-description">Job description</label>
          <textarea
            id="job-description"
            className="textarea"
            required
            value={rawDescription}
            onChange={(e) => setRawDescription(e.target.value)}
            placeholder="Paste the full job posting here"
          />
        </div>
        {error && <p className="error-text">{error}</p>}
        <button className="button" type="submit" disabled={isSubmitting}>
          {isSubmitting ? "Saving..." : "Save job"}
        </button>
      </form>

      <div className="card">
        <h3>Saved jobs</h3>
        {jobs.length === 0 && <p className="muted">No jobs saved yet.</p>}
        {jobs.map((job) => (
          <div key={job.id} style={{ padding: "10px 0", borderBottom: "1px solid var(--color-border)" }}>
            <Link href={`/jobs/${job.id}`}>
              <strong>{job.title}</strong>
            </Link>
            {job.company && <span className="muted"> at {job.company}</span>}
            <p className="muted">{job.parsedRequirements.length} parsed requirements</p>
          </div>
        ))}
      </div>
    </div>
  );
}

export default function JobsPage() {
  return (
    <RequireAuth>
      <JobsContent />
    </RequireAuth>
  );
}
