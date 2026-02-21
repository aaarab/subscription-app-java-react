import { render, screen, waitFor } from "@testing-library/react";
import { describe, it, expect, vi, beforeEach } from "vitest";
import { PlanService } from "app/entities/plan/service/plan.service";
import Pricing from "./pricing";
import { MemoryRouter } from "react-router-dom"; // Added this

vi.mock("app/entities/plan/service/plan.service", () => {
    const PlanServiceMock = vi.fn();
    PlanServiceMock.prototype.query = vi.fn();
    return {
        PlanService: PlanServiceMock,
    };
});

describe("Pricing Component", () => {
    let planServiceMock: any;

    beforeEach(() => {
        vi.clearAllMocks();
        planServiceMock = new PlanService();
    });

    const renderWithRouter = (ui: React.ReactElement) => {
        return render(<MemoryRouter>{ui}</MemoryRouter>);
    };

    it("should display loading state initially", () => {
        planServiceMock.query.mockReturnValue(new Promise(() => {}));

        renderWithRouter(<Pricing />); // Using the helper

        expect(screen.getByText(/Loading plans.../i)).toBeInTheDocument();
    });

    it("should render plans successfully", async () => {
        const mockPlans = [
            {
                code: "1",
                name: "Basic Plan",
                price: 9.99,
                currency: "EUR",
                type: "MONTHLY",
                features: ["Feature 1", "Feature 2"],
            },
        ];

        planServiceMock.query.mockResolvedValue(mockPlans);

        renderWithRouter(<Pricing />);

        await waitFor(() => {
            expect(screen.queryByText(/Loading plans.../i)).not.toBeInTheDocument();
        });

        expect(screen.getByText("Basic Plan")).toBeInTheDocument();
        expect(screen.getByText(/9.99 EUR/i)).toBeInTheDocument();
        expect(screen.getByText("Feature 1")).toBeInTheDocument();
        expect(screen.getByText("Feature 2")).toBeInTheDocument();
    });

    it("should display error message when service fails", async () => {
        planServiceMock.query.mockRejectedValue(new Error("API Error"));

        renderWithRouter(<Pricing />);

        await waitFor(() => {
            expect(screen.getByText(/Failed to load plans/i)).toBeInTheDocument();
        });

        expect(screen.queryByText("Pricing")).toBeInTheDocument();
    });
});
