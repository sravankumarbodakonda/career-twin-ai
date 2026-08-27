import type { JobMatchScore } from "@/lib/types";

function scoreTier(value: number): "low" | "mid" | "high" {
  if (value < 40) return "low";
  if (value < 70) return "mid";
  return "high";
}

export function ScoreBreakdown({ score }: { score: JobMatchScore }) {
  const tier = scoreTier(score.overallScore);

  return (
    <div className="fade-in">
      <div style={{ display: "flex", alignItems: "center", gap: 12, marginBottom: 12 }}>
        <span className={`score-value score-${tier}`}>{score.overallScore.toFixed(0)}%</span>
        <div className="score-bar-track" style={{ flex: 1 }}>
          <div className={`score-bar-fill score-${tier}`} style={{ width: `${Math.min(100, score.overallScore)}%` }} />
        </div>
      </div>
      <table>
        <thead>
          <tr>
            <th>Requirement</th>
            <th>Status</th>
            <th>Similarity</th>
          </tr>
        </thead>
        <tbody>
          {score.breakdown.map((row) => (
            <tr key={row.requirement}>
              <td>{row.requirement}</td>
              <td>
                <span className={`badge ${row.matched ? "matched" : "unmatched"}`}>{row.matched ? "Matched" : "Gap"}</span>
              </td>
              <td>{(row.similarity * 100).toFixed(0)}%</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
