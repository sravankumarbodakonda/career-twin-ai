"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useAuth } from "@/lib/auth-context";
import { ThemeToggle } from "./ThemeToggle";

const LINKS = [
  { href: "/dashboard", label: "Evidence Graph" },
  { href: "/jobs", label: "Target Jobs" },
  { href: "/applications", label: "Applications" },
  { href: "/audit-log", label: "Audit Log" },
];

export function NavBar() {
  const { user, logout } = useAuth();
  const router = useRouter();
  const pathname = usePathname();

  if (!user) return null;

  function handleLogout() {
    logout();
    router.push("/login");
  }

  return (
    <nav className="navbar">
      <div className="navbar-links">
        <span className="navbar-brand">
          <span className="navbar-brand-mark">CT</span>
          career-twin-ai
        </span>
        {LINKS.map((link) => (
          <Link
            key={link.href}
            href={link.href}
            className={`navbar-link${pathname?.startsWith(link.href) ? " active" : ""}`}
          >
            {link.label}
          </Link>
        ))}
      </div>
      <div className="navbar-links">
        <span className="muted">{user.displayName}</span>
        <ThemeToggle />
        <button className="button secondary" onClick={handleLogout}>
          Log out
        </button>
      </div>
    </nav>
  );
}
