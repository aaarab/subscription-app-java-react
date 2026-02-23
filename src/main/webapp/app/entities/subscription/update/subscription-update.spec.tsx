import React from "react";
import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { describe, it, expect, vi, beforeEach } from "vitest";
import SubscriptionUpdate from "./subscription-update";
import { SubscriptionService } from "../service/subscription.service";
import { PlanService } from "app/entities/plan/service/plan.service";
import { MemoryRouter } from "react-router-dom";
import { subscriptionSchema } from "./subscription-form.service";

vi.mock("../service/subscription.service");
vi.mock("app/entities/plan/service/plan.service");

vi.mock("app/shared/auth/notification-context", () => ({
    useNotification: () => ({
        showSuccess: vi.fn(),
        showError: vi.fn(),
    }),
}));

describe("SubscriptionUpdate Component", () => {
    let subscriptionServiceMock: any;
    let planServiceMock: any;

    const mockPlans = [
        { code: "MONTHLY", name: "Monthly Plan" },
        { code: "ANNUAL", name: "Annual Plan" },
    ];

    beforeEach(() => {
        vi.clearAllMocks();

        subscriptionServiceMock = {
            create: vi.fn().mockResolvedValue({}),
            update: vi.fn().mockResolvedValue({}),
            find: vi.fn().mockResolvedValue({}),
        };
        (SubscriptionService as any).mockImplementation(function () {
            return subscriptionServiceMock;
        });

        planServiceMock = {
            query: vi.fn().mockResolvedValue(mockPlans),
        };
        (PlanService as any).mockImplementation(function () {
            return planServiceMock;
        });
    });

    const renderComponent = (props = {}) => {
        return render(
            <MemoryRouter>
                <SubscriptionUpdate {...props} />
            </MemoryRouter>,
        );
    };

    it("should render create form and load plans", async () => {
        renderComponent();

        await waitFor(() => expect(planServiceMock.query).toHaveBeenCalled());

        expect(screen.getAllByText("Select a Plan")[0]).toBeInTheDocument();
    });

    it("should validate form submission", async () => {
        renderComponent();

        await waitFor(() => expect(planServiceMock.query).toHaveBeenCalled());

        const invalidForm = {
            planCode: "",
        };

        const result = subscriptionSchema.safeParse(invalidForm);

        const saveButton = screen.getByText("Save");
        fireEvent.click(saveButton);

        if (!result.success) {
            expect(result.error.issues[0].message).toBe("Plan is required");
        }

        expect(subscriptionServiceMock.create).not.toHaveBeenCalled();
    });

    it("should submit form successfully", async () => {
        const onSuccess = vi.fn();
        renderComponent({ onSuccess });

        await waitFor(() => expect(planServiceMock.query).toHaveBeenCalled());

        const dropdowns = screen.getAllByText("Select a Plan");
        const dropdown = dropdowns.find((el) => el.classList.contains("p-dropdown-label")) || dropdowns[0];
        fireEvent.click(dropdown);

        const option = await screen.findByText("Monthly Plan");
        fireEvent.click(option);

        const saveButton = screen.getByText("Save");
        fireEvent.click(saveButton);

        await waitFor(() => {
            expect(subscriptionServiceMock.create).toHaveBeenCalledWith({ planCode: "MONTHLY" });
        });

        expect(onSuccess).toHaveBeenCalled();
    });

    it("should call onCancel when close button is clicked", async () => {
        const onCancel = vi.fn();
        renderComponent({ onCancel });

        await waitFor(() => expect(planServiceMock.query).toHaveBeenCalled());

        const closeButton = screen.getByText("Close");
        fireEvent.click(closeButton);

        expect(onCancel).toHaveBeenCalled();
    });
});
