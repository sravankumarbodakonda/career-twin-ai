"use client";

import { useEffect, useState } from "react";
import { RequireAuth } from "@/components/RequireAuth";
import { api } from "@/lib/api-client";
import type { AuditLogEntry } from "@/lib/types";

function AuditLogContent() {
  const [entries, setEntries] = useState<AuditLogEntry[]>([]);

  useEffect(() => {
    api.getAuditLog().then((page) => setEntries(page.content));
  }, []);

  return (
    <div className="container">
      <h1>Audit Log</h1>
      <p className="muted">Every agent action and human decision, in order. This table is append-only.</p>

      <div className="card">
        <table>
          <thead>
            <tr>
              <th>When</th>
              <th>Actor</th>
              <th>Action</th>
              <th>Entity</th>
            </tr>
          </thead>
          <tbody>
            {entries.map((entry) => (
              <tr key={entry.id} className="fade-in">
                <td>{new Date(entry.createdAt).toLocaleString()}</td>
                <td>
                  <span className={`badge actor-${entry.actor.toLowerCase()}`}>{entry.actor}</span>
                </td>
                <td>{entry.actionType}</td>
                <td>{entry.entityType}</td>
              </tr>
            ))}
          </tbody>
        </table>
        {entries.length === 0 && (
          <div className="empty-state">
            <p>No activity yet. Actions you take will appear here in order.</p>
          </div>
        )}
      </div>
    </div>
  );
}

export default function AuditLogPage() {
  return (
    <RequireAuth>
      <AuditLogContent />
    </RequireAuth>
  );
}
