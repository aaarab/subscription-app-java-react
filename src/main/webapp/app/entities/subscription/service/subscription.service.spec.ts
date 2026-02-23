import { describe, it, expect, vi, beforeEach } from "vitest";
import axios from "axios";
import { SubscriptionService } from "./subscription.service";

vi.mock("axios");

describe("SubscriptionService", () => {
    let service: SubscriptionService;

    beforeEach(() => {
        service = new SubscriptionService();
    });

    it("should query subscriptions", async () => {
        const mockData = [{ id: 1, status: "ACTIVE" }];
        const mockHeaders = { "x-total-count": "1" };
        (axios.get as any).mockResolvedValue({ data: mockData, headers: mockHeaders });

        const result = await service.query({ page: 0, size: 10 });

        expect(axios.get).toHaveBeenCalledWith("api/subscriptions", {
            params: { page: 0, size: 10, sort: undefined },
        });
        expect(result.data).toEqual(mockData);
        expect(result.total).toEqual(1);
    });

    it("should create a subscription", async () => {
        const mockData = { id: 123 };
        (axios.post as any).mockResolvedValue({ data: mockData });
        const result = await service.create({ id: 123 });
        expect(axios.post).toHaveBeenCalledWith("api/subscriptions", { id: 123 });
        expect(result).toEqual(mockData);
    });

    it("should cancel subscription", async () => {
        (axios.post as any).mockResolvedValue({});
        await service.cancel();
        expect(axios.post).toHaveBeenCalledWith("api/subscriptions/cancel");
    });

    it("should change plan", async () => {
        (axios.post as any).mockResolvedValue({});
        await service.changePlan("GOLD");
        expect(axios.post).toHaveBeenCalledWith("api/subscriptions/change-plan", { planCode: "GOLD" });
    });
});
