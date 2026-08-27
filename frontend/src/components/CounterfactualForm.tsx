"use client";

import { useState, type FormEvent } from "react";
import { api, ApiError } from "@/lib/api-client";
import type { CounterfactualResult, EvidenceCategory } from "@/lib/types";
import { ScoreBreakdown } from "./ScoreBreakdown";

const CATEGORIES: EvidenceCategory[] = ["SKILL", "PROJECT", "EXPERIENCE", "CERTIFICATION"];

export function CounterfactualForm({ jobId }: { jobId: string }) {
  const [claimText, setClaimText] = useState("");
  const [category, setCategory] = useState<EvidenceCategory>("SKILL");
  const [result, setResult] = useState<CounterfactualResult | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    setIsSubmitting(true);
    try {
      const response = await api.runCounterfactual(jobId, [{ claimText, category }]);
      setResult(response);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not run this simulation.");
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <div className="card">
      <h3>Counterfactual simulator</h3>
      <p className="muted">
        &ldquo;If I learn or build this, how would my match change?&rdquo; This never adds real evidence &mdash; it only
        simulates.
      </p>
      <form onSubmit={handleSubmit} style={{ display: "flex", gap: 8, alignItems: "flex-end", flexWrap: "wrap" }}>
        <div className="form-field" style={{ flex: 1, minWidth: 240, marginBottom: 0 }}>
          <label htmlFor="hypothetical-claim">Hypothetical skill or project</label>
          <input
            id="hypothetical-claim"
            className="input"
            required
            value={claimText}
            onChange={(e) => setClaimText(e.target.value)}
            placeholder="e.g. Completed AWS Solutions Architect certification"
          />
        </div>
        <div className="form-field" style={{ marginBottom: 0 }}>
          <label htmlFor="hypothetical-category">Category</label>
          <select
            id="hypothetical-category"
            className="input"
            value={category}
            onChange={(e) => setCategory(e.target.value as EvidenceCategory)}
          >
            {CATEGORIES.map((c) => (
              <option key={c} value={c}>
                {c}
              </option>
            ))}
          </select>
        </div>
        <button className="button" type="submit" disabled={isSubmitting}>
          {isSubmitting ? "Simulating..." : "Simulate"}
        </button>
      </form>
      {error && <p className="error-text">{error}</p>}

      {result && (
        <div style={{ marginTop: 16 }}>
          <p>
            Current match: <strong>{result.currentScore.overallScore.toFixed(0)}%</strong> &rarr; Simulated:{" "}
            <strong>{result.simulatedScore.overallScore.toFixed(0)}%</strong> ({result.scoreDelta >= 0 ? "+" : ""}
            {result.scoreDelta.toFixed(1)} points)
          </p>
          <ScoreBreakdown score={result.simulatedScore} />
        </div>
      )}
    </div>
  );
}
