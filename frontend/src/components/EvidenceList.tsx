"use client";

import { useState } from "react";
import { api } from "@/lib/api-client";
import type { EvidenceItem } from "@/lib/types";

interface Props {
  items: EvidenceItem[];
  onChange: () => void;
}

export function EvidenceList({ items, onChange }: Props) {
  const [pendingId, setPendingId] = useState<string | null>(null);

  async function toggleVerified(item: EvidenceItem) {
    setPendingId(item.id);
    try {
      await api.updateEvidenceItem(item.id, { verified: !item.verified });
      onChange();
    } finally {
      setPendingId(null);
    }
  }

  if (items.length === 0) {
    return (
      <div className="empty-state">
        <svg
          className="empty-state-icon"
          width="32"
          height="32"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="1.5"
        >
          <path d="M3 7h5l2 2h11v9a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V7z" />
          <path d="M3 7V5a1 1 0 0 1 1-1h4l2 2" />
        </svg>
        <p>No evidence yet. Upload a resume, connect a GitHub repo, or add a certificate below.</p>
      </div>
    );
  }

  return (
    <table>
      <thead>
        <tr>
          <th>Claim</th>
          <th>Category</th>
          <th>Verified</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        {items.map((item) => (
          <tr key={item.id}>
            <td>{item.claimText}</td>
            <td>
              <span className="badge category">{item.category}</span>
            </td>
            <td>
              <span className={`badge ${item.verified ? "verified" : "unverified"}`}>
                {item.verified ? "Verified" : "Unverified"}
              </span>
            </td>
            <td>
              <button className="button secondary" disabled={pendingId === item.id} onClick={() => toggleVerified(item)}>
                {item.verified ? "Mark unverified" : "Mark verified"}
              </button>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
