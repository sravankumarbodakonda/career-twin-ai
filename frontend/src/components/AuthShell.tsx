import type { ReactNode } from "react";
import { ThemeToggle } from "./ThemeToggle";

export function AuthShell({ children }: { children: ReactNode }) {
  return (
    <div style={{ minHeight: "calc(100vh - 0px)", display: "flex", flexDirection: "column" }}>
      <div style={{ display: "flex", justifyContent: "flex-end", padding: 16 }}>
        <ThemeToggle />
      </div>
      <div className="container fade-in" style={{ maxWidth: 420, flex: 1 }}>
        <div style={{ textAlign: "center", marginBottom: 24 }}>
          <span className="navbar-brand-mark" style={{ width: 40, height: 40, fontSize: 18, borderRadius: 12 }}>
            CT
          </span>
          <h1 style={{ margin: "12px 0 4px" }}>career-twin-ai</h1>
          <p className="muted">Evidence-first career intelligence</p>
        </div>
        {children}
      </div>
    </div>
  );
}
