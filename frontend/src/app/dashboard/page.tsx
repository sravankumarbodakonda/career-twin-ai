"use client";

import { useCallback, useEffect, useState } from "react";
import { RequireAuth } from "@/components/RequireAuth";
import { EvidenceList } from "@/components/EvidenceList";
import { EvidenceUploadForm } from "@/components/EvidenceUploadForm";
import { api } from "@/lib/api-client";
import { useToast } from "@/lib/toast-context";
import type { EvidenceItem } from "@/lib/types";

function DashboardContent() {
  const { showToast } = useToast();
  const [items, setItems] = useState<EvidenceItem[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  const refresh = useCallback(() => {
    api
      .getEvidenceGraph()
      .then(setItems)
      .finally(() => setIsLoading(false));
  }, []);

  useEffect(() => {
    refresh();
  }, [refresh]);

  function handleUploaded() {
    refresh();
    showToast("Evidence added to your Career Evidence Graph.", "success");
  }

  const verifiedCount = items.filter((i) => i.verified).length;
  const sourceCount = new Set(items.map((i) => i.evidenceSourceId)).size;

  return (
    <div className="container">
      <h1>Career Evidence Graph</h1>
      <p className="muted">
        Every claim here traces back to a resume, a public GitHub repository, or a certificate you uploaded. Only verified
        claims are used when generating a tailored resume.
      </p>

      {!isLoading && items.length > 0 && (
        <div className="stat-grid fade-in">
          <div className="stat-card">
            <div className="stat-card-value">{items.length}</div>
            <div className="stat-card-label">Evidence claims</div>
          </div>
          <div className="stat-card">
            <div className="stat-card-value">{verifiedCount}</div>
            <div className="stat-card-label">Verified</div>
          </div>
          <div className="stat-card">
            <div className="stat-card-value">{sourceCount}</div>
            <div className="stat-card-label">Sources connected</div>
          </div>
        </div>
      )}

      <EvidenceUploadForm onUploaded={handleUploaded} />

      <div className="card">
        <h3>
          Evidence items ({verifiedCount}/{items.length} verified)
        </h3>
        {isLoading ? (
          <div style={{ display: "flex", flexDirection: "column", gap: 8 }}>
            <div className="skeleton" style={{ height: 20, width: "80%" }} />
            <div className="skeleton" style={{ height: 20, width: "60%" }} />
            <div className="skeleton" style={{ height: 20, width: "70%" }} />
          </div>
        ) : (
          <EvidenceList items={items} onChange={refresh} />
        )}
      </div>
    </div>
  );
}

export default function DashboardPage() {
  return (
    <RequireAuth>
      <DashboardContent />
    </RequireAuth>
  );
}
