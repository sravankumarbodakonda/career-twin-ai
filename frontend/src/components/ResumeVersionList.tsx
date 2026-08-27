"use client";

import { useState } from "react";
import { api, ApiError } from "@/lib/api-client";
import { useToast } from "@/lib/toast-context";
import type { ResumeVersion } from "@/lib/types";

interface Props {
  jobId: string;
  versions: ResumeVersion[];
  onGenerated: () => void;
  onQueued: () => void;
}

export function ResumeVersionList({ jobId, versions, onGenerated, onQueued }: Props) {
  const { showToast } = useToast();
  const [error, setError] = useState<string | null>(null);
  const [isGenerating, setIsGenerating] = useState(false);
  const [queueingId, setQueueingId] = useState<string | null>(null);

  async function handleGenerate() {
    setError(null);
    setIsGenerating(true);
    try {
      await api.generateResume(jobId);
      onGenerated();
      showToast("New resume version drafted from your verified evidence.", "success");
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not generate a resume version.");
    } finally {
      setIsGenerating(false);
    }
  }

  async function handleQueue(versionId: string) {
    setQueueingId(versionId);
    try {
      await api.createApplicationPackage(jobId, versionId);
      onQueued();
      showToast("Queued for your approval — nothing is submitted externally.", "success");
    } catch {
      showToast("Could not queue this application package.", "error");
    } finally {
      setQueueingId(null);
    }
  }

  return (
    <div className="card">
      <h3>Tailored resume versions</h3>
      <p className="muted">
        Drafted only from your verified evidence &mdash; nothing here is invented. Generation mode shows whether Claude
        phrased it or the deterministic template did.
      </p>
      <button className="button" onClick={handleGenerate} disabled={isGenerating}>
        {isGenerating ? "Generating..." : "Generate new version"}
      </button>
      {error && <p className="error-text">{error}</p>}

      {versions.map((version) => (
        <div key={version.id} className="card fade-in" style={{ marginTop: 12 }}>
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
            <strong style={{ display: "flex", alignItems: "center", gap: 8 }}>
              Version {version.versionNumber}
              <span className="badge category">{version.generationMode}</span>
            </strong>
            <button className="button secondary" disabled={queueingId === version.id} onClick={() => handleQueue(version.id)}>
              {queueingId === version.id ? "Queueing..." : "Queue for approval"}
            </button>
          </div>
          {version.content.sections.map((section) => (
            <div key={section.sectionTitle} style={{ marginTop: 10 }}>
              <strong>{section.sectionTitle}</strong>
              <ul>
                {section.bullets.map((bullet, idx) => (
                  <li key={idx}>{bullet}</li>
                ))}
              </ul>
            </div>
          ))}
        </div>
      ))}
    </div>
  );
}
