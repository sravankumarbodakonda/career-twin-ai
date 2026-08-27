import type {
  ApplicationPackage,
  AuditLogPage,
  AuthResponse,
  CounterfactualResult,
  EvidenceItem,
  EvidenceSource,
  JobMatchScore,
  ResumeVersion,
  TargetJob,
} from "./types";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";
const TOKEN_STORAGE_KEY = "career-twin-token";

export class ApiError extends Error {
  constructor(
    message: string,
    public status: number,
  ) {
    super(message);
    this.name = "ApiError";
  }
}

export function getStoredToken(): string | null {
  if (typeof window === "undefined") return null;
  return window.localStorage.getItem(TOKEN_STORAGE_KEY);
}

export function storeToken(token: string): void {
  window.localStorage.setItem(TOKEN_STORAGE_KEY, token);
}

export function clearStoredToken(): void {
  window.localStorage.removeItem(TOKEN_STORAGE_KEY);
}

async function apiFetch<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = getStoredToken();
  const headers = new Headers(options.headers);
  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }
  if (options.body && !(options.body instanceof FormData)) {
    headers.set("Content-Type", "application/json");
  }

  const response = await fetch(`${API_BASE_URL}${path}`, { ...options, headers });

  if (!response.ok) {
    let message = `Request failed with status ${response.status}`;
    try {
      const body = await response.json();
      message = body.message ?? message;
    } catch {
      // response had no JSON body; keep the default message
    }
    throw new ApiError(message, response.status);
  }

  if (response.status === 204) {
    return undefined as T;
  }
  return response.json() as Promise<T>;
}

export const api = {
  register: (email: string, password: string, displayName: string) =>
    apiFetch<AuthResponse>("/api/auth/register", { method: "POST", body: JSON.stringify({ email, password, displayName }) }),

  login: (email: string, password: string) =>
    apiFetch<AuthResponse>("/api/auth/login", { method: "POST", body: JSON.stringify({ email, password }) }),

  getEvidenceGraph: () => apiFetch<EvidenceItem[]>("/api/evidence"),

  uploadResume: (file: File) => {
    const formData = new FormData();
    formData.append("file", file);
    return apiFetch<EvidenceSource>("/api/evidence/resume", { method: "POST", body: formData });
  },

  uploadCertificate: (file: File) => {
    const formData = new FormData();
    formData.append("file", file);
    return apiFetch<EvidenceSource>("/api/evidence/certificate", { method: "POST", body: formData });
  },

  ingestGithub: (repoUrl: string) =>
    apiFetch<EvidenceSource>("/api/evidence/github", { method: "POST", body: JSON.stringify({ repoUrl }) }),

  updateEvidenceItem: (id: string, update: { verified?: boolean; claimText?: string }) =>
    apiFetch<EvidenceItem>(`/api/evidence/${id}`, { method: "PATCH", body: JSON.stringify(update) }),

  listJobs: () => apiFetch<TargetJob[]>("/api/jobs"),

  createJob: (title: string, company: string | null, rawDescription: string) =>
    apiFetch<TargetJob>("/api/jobs", { method: "POST", body: JSON.stringify({ title, company, rawDescription }) }),

  getScore: (jobId: string) => apiFetch<JobMatchScore>(`/api/jobs/${jobId}/score`),

  runCounterfactual: (jobId: string, hypotheticalClaims: { claimText: string; category: string }[]) =>
    apiFetch<CounterfactualResult>(`/api/jobs/${jobId}/counterfactual`, {
      method: "POST",
      body: JSON.stringify({ hypotheticalClaims }),
    }),

  generateResume: (jobId: string) => apiFetch<ResumeVersion>(`/api/resumes/${jobId}/generate`, { method: "POST" }),

  listResumeVersions: (jobId: string) => apiFetch<ResumeVersion[]>(`/api/resumes/${jobId}/versions`),

  createApplicationPackage: (targetJobId: string, resumeVersionId: string) =>
    apiFetch<ApplicationPackage>("/api/applications", {
      method: "POST",
      body: JSON.stringify({ targetJobId, resumeVersionId }),
    }),

  listApplicationPackages: () => apiFetch<ApplicationPackage[]>("/api/applications"),

  approveApplicationPackage: (id: string) => apiFetch<ApplicationPackage>(`/api/applications/${id}/approve`, { method: "POST" }),

  rejectApplicationPackage: (id: string) => apiFetch<ApplicationPackage>(`/api/applications/${id}/reject`, { method: "POST" }),

  getAuditLog: (page = 0, size = 50) => apiFetch<AuditLogPage>(`/api/audit-log?page=${page}&size=${size}`),
};
