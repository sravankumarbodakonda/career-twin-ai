import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { EvidenceList } from "../EvidenceList";
import { api } from "@/lib/api-client";
import type { EvidenceItem } from "@/lib/types";

jest.mock("@/lib/api-client", () => ({
  api: {
    updateEvidenceItem: jest.fn().mockResolvedValue({}),
  },
}));

const items: EvidenceItem[] = [
  {
    id: "ev-1",
    evidenceSourceId: "src-1",
    claimText: "Built a REST API with Spring Boot",
    category: "PROJECT",
    verified: false,
    createdAt: "2026-01-01T00:00:00Z",
  },
];

describe("EvidenceList", () => {
  it("shows a message when there is no evidence", () => {
    render(<EvidenceList items={[]} onChange={jest.fn()} />);
    expect(screen.getByText(/No evidence yet/)).toBeInTheDocument();
  });

  it("renders each evidence item's claim and verification badge", () => {
    render(<EvidenceList items={items} onChange={jest.fn()} />);
    expect(screen.getByText("Built a REST API with Spring Boot")).toBeInTheDocument();
    expect(screen.getByText("Unverified")).toBeInTheDocument();
  });

  it("calls the API and onChange when marking an item verified", async () => {
    const onChange = jest.fn();
    render(<EvidenceList items={items} onChange={onChange} />);

    fireEvent.click(screen.getByText("Mark verified"));

    await waitFor(() => expect(api.updateEvidenceItem).toHaveBeenCalledWith("ev-1", { verified: true }));
    expect(onChange).toHaveBeenCalled();
  });
});
