"use client";

import { useCallback, useEffect, useState } from "react";
import { useParams } from "next/navigation";
import { RequireAuth } from "@/components/RequireAuth";
import { ScoreBreakdown } from "@/components/ScoreBreakdown";
import { CounterfactualForm } from "@/components/CounterfactualForm";
import { ResumeVersionList } from "@/components/ResumeVersionList";
import { api } from "@/lib/api-client";
import type { JobMatchScore, ResumeVersion, TargetJob } from "@/lib/types";

function JobDetailContent({ jobId }: { jobId: string }) {
  const [job, setJob] = useState<TargetJob | null>(null);
  const [score, setScore] = useState<JobMatchScore | null>(null);
  const [versions, setVersions] = useState<ResumeVersion[]>([]);

  const refreshJob = useCallback(() => {
    api.listJobs().then((jobs) => setJob(jobs.find((j) => j.id === jobId) ?? null));
  }, [jobId]);

  const refreshScore = useCallback(() => {
    api.getScore(jobId).then(setScore);
  }, [jobId]);

  const refreshVersions = useCallback(() => {
    api.listResumeVersions(jobId).then(setVersions);
  }, [jobId]);

  useEffect(() => {
    refreshJob();
    refreshScore();
    refreshVersions();
  }, [refreshJob, refreshScore, refreshVersions]);

  if (!job) return <div className="container muted">Loading...</div>;

  return (
    <div className="container">
      <h1>{job.title}</h1>
      {job.company && <p className="muted">{job.company}</p>}

      <div className="card">
        <h3>Match score</h3>
        {score ? (
          <ScoreBreakdown score={score} />
        ) : (
          <div className="skeleton" style={{ height: 60 }} />
        )}
      </div>

      <CounterfactualForm jobId={jobId} />

      <ResumeVersionList jobId={jobId} versions={versions} onGenerated={refreshVersions} onQueued={() => {}} />
    </div>
  );
}

export default function JobDetailPage() {
  const params = useParams<{ id: string }>();

  return (
    <RequireAuth>
      <JobDetailContent jobId={params.id} />
    </RequireAuth>
  );
}
