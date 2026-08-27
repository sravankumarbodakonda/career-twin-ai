import { render, screen } from "@testing-library/react";
import { ScoreBreakdown } from "../ScoreBreakdown";
import type { JobMatchScore } from "@/lib/types";

const score: JobMatchScore = {
  id: "score-1",
  targetJobId: "job-1",
  overallScore: 72.5,
  computedAt: "2026-01-01T00:00:00Z",
  breakdown: [
    { requirement: "Java", matched: true, matchedEvidenceItemIds: ["ev-1"], similarity: 0.9 },
    { requirement: "Kubernetes", matched: false, matchedEvidenceItemIds: [], similarity: 0.1 },
  ],
};

describe("ScoreBreakdown", () => {
  it("renders the overall score", () => {
    render(<ScoreBreakdown score={score} />);
    expect(screen.getByText("73%")).toBeInTheDocument();
  });

  it("labels matched and unmatched requirements distinctly", () => {
    render(<ScoreBreakdown score={score} />);
    expect(screen.getByText("Matched")).toBeInTheDocument();
    expect(screen.getByText("Gap")).toBeInTheDocument();
  });

  it("renders every requirement row", () => {
    render(<ScoreBreakdown score={score} />);
    expect(screen.getByText("Java")).toBeInTheDocument();
    expect(screen.getByText("Kubernetes")).toBeInTheDocument();
  });
});
