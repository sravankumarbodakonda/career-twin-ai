export type EvidenceCategory = "SKILL" | "PROJECT" | "EXPERIENCE" | "CERTIFICATION";
export type SourceType = "RESUME" | "GITHUB_REPO" | "CERTIFICATE" | "USER_STATEMENT";
export type GenerationMode = "LLM" | "TEMPLATE";
export type ApplicationStatus = "PENDING_APPROVAL" | "APPROVED" | "REJECTED";
export type AuditActor = "USER" | "AGENT";

export interface UserSummary {
  id: string;
  email: string;
  displayName: string;
}

export interface AuthResponse {
  token: string;
  expiresAt: string;
  user: UserSummary;
}

export interface EvidenceItem {
  id: string;
  evidenceSourceId: string;
  claimText: string;
  category: EvidenceCategory;
  verified: boolean;
  createdAt: string;
}

export interface EvidenceSource {
  id: string;
  sourceType: SourceType;
  originalFilename: string | null;
  sourceUrl: string | null;
  ingestedAt: string;
  evidenceItems: EvidenceItem[];
}

export interface TargetJob {
  id: string;
  title: string;
  company: string | null;
  rawDescription: string;
  parsedRequirements: string[];
  createdAt: string;
}

export interface RequirementMatch {
  requirement: string;
  matched: boolean;
  matchedEvidenceItemIds: string[];
  similarity: number;
}

export interface JobMatchScore {
  id: string;
  targetJobId: string;
  overallScore: number;
  breakdown: RequirementMatch[];
  computedAt: string;
}

export interface CounterfactualResult {
  currentScore: JobMatchScore;
  simulatedScore: JobMatchScore;
  scoreDelta: number;
}

export interface ResumeSection {
  sectionTitle: string;
  bullets: string[];
}

export interface ResumeVersion {
  id: string;
  targetJobId: string;
  versionNumber: number;
  generationMode: GenerationMode;
  content: { sections: ResumeSection[] };
  createdAt: string;
}

export interface ApplicationPackage {
  id: string;
  targetJobId: string;
  resumeVersionId: string;
  status: ApplicationStatus;
  reviewedBy: string | null;
  reviewedAt: string | null;
  createdAt: string;
}

export interface AuditLogEntry {
  id: string;
  actor: AuditActor;
  actionType: string;
  entityType: string;
  entityId: string | null;
  details: Record<string, unknown> | null;
  createdAt: string;
}

export interface AuditLogPage {
  content: AuditLogEntry[];
  totalElements: number;
  totalPages: number;
  number: number;
}
