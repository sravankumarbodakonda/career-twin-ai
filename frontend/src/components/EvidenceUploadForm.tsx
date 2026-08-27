"use client";

import { useState, type FormEvent } from "react";
import { api, ApiError } from "@/lib/api-client";
import { SAMPLE_RESUME_TEXT } from "@/lib/sample-data";

interface Props {
  onUploaded: () => void;
}

export function EvidenceUploadForm({ onUploaded }: Props) {
  const [repoUrl, setRepoUrl] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState<string | null>(null);

  async function withBusy(label: string, action: () => Promise<unknown>) {
    setError(null);
    setBusy(label);
    try {
      await action();
      onUploaded();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Upload failed. Please try again.");
    } finally {
      setBusy(null);
    }
  }

  function handleResumeChange(event: FormEvent<HTMLInputElement>) {
    const file = event.currentTarget.files?.[0];
    if (!file) return;
    withBusy("resume", () => api.uploadResume(file));
    event.currentTarget.value = "";
  }

  function handleCertificateChange(event: FormEvent<HTMLInputElement>) {
    const file = event.currentTarget.files?.[0];
    if (!file) return;
    withBusy("certificate", () => api.uploadCertificate(file));
    event.currentTarget.value = "";
  }

  function handleGithubSubmit(event: FormEvent) {
    event.preventDefault();
    if (!repoUrl.trim()) return;
    withBusy("github", () => api.ingestGithub(repoUrl.trim())).then(() => setRepoUrl(""));
  }

  function handleLoadSampleResume() {
    const file = new File([SAMPLE_RESUME_TEXT], "sample-resume.txt", { type: "text/plain" });
    withBusy("sample-resume", () => api.uploadResume(file));
  }

  return (
    <div className="card">
      <h3>Add evidence</h3>
      <div className="form-field">
        <label htmlFor="resume-upload">Resume (PDF or DOCX)</label>
        <div style={{ display: "flex", gap: 8, alignItems: "center" }}>
          <input id="resume-upload" type="file" accept=".pdf,.docx,.txt" onChange={handleResumeChange} disabled={busy === "resume"} />
          <button
            type="button"
            className="button secondary"
            onClick={handleLoadSampleResume}
            disabled={busy === "sample-resume"}
          >
            {busy === "sample-resume" ? "Loading..." : "Or load sample resume"}
          </button>
        </div>
      </div>
      <div className="form-field">
        <label htmlFor="certificate-upload">Certificate (PDF)</label>
        <input
          id="certificate-upload"
          type="file"
          accept=".pdf,.txt"
          onChange={handleCertificateChange}
          disabled={busy === "certificate"}
        />
      </div>
      <form onSubmit={handleGithubSubmit} className="form-field">
        <label htmlFor="github-url">Public GitHub repository URL</label>
        <div style={{ display: "flex", gap: 8 }}>
          <input
            id="github-url"
            className="input"
            placeholder="https://github.com/your-username/your-project"
            value={repoUrl}
            onChange={(e) => setRepoUrl(e.target.value)}
          />
          <button className="button" type="submit" disabled={busy === "github"}>
            {busy === "github" ? "Connecting..." : "Connect"}
          </button>
        </div>
      </form>
      {error && <p className="error-text">{error}</p>}
    </div>
  );
}
