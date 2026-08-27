"use client";

import { useEffect, useState } from "react";
import { RequireAuth } from "@/components/RequireAuth";
import { api } from "@/lib/api-client";
import { useToast } from "@/lib/toast-context";
import type { ApplicationPackage } from "@/lib/types";

function ApplicationsContent() {
  const { showToast } = useToast();
  const [packages, setPackages] = useState<ApplicationPackage[]>([]);
  const [actingId, setActingId] = useState<string | null>(null);

  function refresh() {
    api.listApplicationPackages().then(setPackages);
  }

  useEffect(refresh, []);

  async function act(id: string, action: "approve" | "reject") {
    setActingId(id);
    try {
      if (action === "approve") {
        await api.approveApplicationPackage(id);
        showToast("Application package approved.", "success");
      } else {
        await api.rejectApplicationPackage(id);
        showToast("Application package rejected.", "info");
      }
      refresh();
    } catch {
      showToast("Could not update this application package.", "error");
    } finally {
      setActingId(null);
    }
  }

  return (
    <div className="container">
      <h1>Application Approval Queue</h1>
      <p className="muted">
        career-twin-ai never submits an application to any external job board on its own. Every package here waits for you
        to approve or reject it &mdash; approval marks it ready for you to submit yourself.
      </p>

      {packages.length === 0 && (
        <div className="card empty-state">
          <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" className="empty-state-icon">
            <path d="M9 12l2 2 4-4" />
            <circle cx="12" cy="12" r="9" />
          </svg>
          <p>No application packages queued yet. Generate a resume version from a job page and queue it here.</p>
        </div>
      )}

      {packages.map((pkg) => (
        <div key={pkg.id} className="card fade-in">
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
            <div>
              <span className={`badge status-${pkg.status.toLowerCase()}`}>{pkg.status.replace("_", " ")}</span>
              <p className="muted">Created {new Date(pkg.createdAt).toLocaleString()}</p>
            </div>
            {pkg.status === "PENDING_APPROVAL" && (
              <div style={{ display: "flex", gap: 8 }}>
                <button className="button" disabled={actingId === pkg.id} onClick={() => act(pkg.id, "approve")}>
                  Approve
                </button>
                <button className="button danger" disabled={actingId === pkg.id} onClick={() => act(pkg.id, "reject")}>
                  Reject
                </button>
              </div>
            )}
          </div>
        </div>
      ))}
    </div>
  );
}

export default function ApplicationsPage() {
  return (
    <RequireAuth>
      <ApplicationsContent />
    </RequireAuth>
  );
}
