import React from "react";
import { render, screen, waitFor, fireEvent } from "@testing-library/react";
import { describe, it, expect, vi, beforeEach } from "vitest";
import SubscriptionList from "./subscription-list";
import { SubscriptionStatus } from "app/entities/enumerations/subscription-status.enum";
import { ITEMS_PER_PAGE } from "app/config/constants";

const { mockQuery, mockCancel } = vi.hoisted(() => ({
    mockQuery: vi.fn(),
    mockCancel: vi.fn(),
}));

vi.mock("../service/subscription.service", () => {
    return {
        SubscriptionService: vi.fn().mockImplementation(function () {
            return {
                query: mockQuery,
                cancel: mockCancel,
            };
        }),
    };
});

vi.mock("app/shared/auth/notification-context", () => ({
    useNotification: () => ({
        showSuccess: vi.fn(),
        showError: vi.fn(),
    }),
}));
vi.mock("app/shared/auth/confirmation-context", () => ({
    useConfirmation: () => ({
        confirm: vi.fn(({ accept }) => accept()), // Auto-accept confirmation
    }),
}));

describe("SubscriptionList Component", () => {
    const mockSubscriptions = [
        { id: 1, planName: "Gold", startDate: "2023-01-01", endDate: "2023-02-01", status: SubscriptionStatus.ACTIVE },
        {
            id: 2,
            planName: "Silver",
            startDate: "2022-01-01",
            endDate: "2022-02-01",
            status: SubscriptionStatus.EXPIRED,
        },
    ];

    beforeEach(() => {
        vi.clearAllMocks();
        mockQuery.mockResolvedValue({ data: mockSubscriptions, total: 2 });
        mockCancel.mockResolvedValue({});
    });

    it("should render the list of subscriptions", async () => {
        render(<SubscriptionList />);

        expect(screen.getByText("Subscriptions")).toBeInTheDocument();

        await waitFor(() => {
            expect(mockQuery).toHaveBeenCalled();
        });

        expect(screen.getByText("Gold")).toBeInTheDocument();
        expect(screen.getByText("Silver")).toBeInTheDocument();
        expect(screen.getByText("ACTIVE")).toBeInTheDocument();
        expect(screen.getByText("EXPIRED")).toBeInTheDocument();
    });

    it("should handle pagination", async () => {
        render(<SubscriptionList />);
        await waitFor(() => expect(mockQuery).toHaveBeenCalled());

        expect(mockQuery).toHaveBeenCalledWith(
            expect.objectContaining({
                page: 0,
                size: ITEMS_PER_PAGE,
            }),
        );
    });

    it("should allow cancelling an active subscription", async () => {
        render(<SubscriptionList />);
        await waitFor(() => expect(mockQuery).toHaveBeenCalled());

        const cancelButtons = screen.getAllByLabelText("Cancel");
        expect(cancelButtons.length).toBe(1); // Only one active subscription

        fireEvent.click(cancelButtons[0]);

        await waitFor(() => {
            expect(mockCancel).toHaveBeenCalled();
        });
    });
});
