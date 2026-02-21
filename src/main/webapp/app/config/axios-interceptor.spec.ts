import { describe, it, expect, vi, beforeEach } from "vitest";
import axios from "axios";
import setupAxiosInterceptors from "./axios-interceptor";

describe("Axios Interceptor", () => {
    describe("setupAxiosInterceptors", () => {
        const client = axios;
        const onUnauthenticated = vi.fn();

        beforeEach(() => {
            vi.clearAllMocks();
            setupAxiosInterceptors(onUnauthenticated);
        });

        it("onRequestSuccess is called on fulfilled request", () => {
            const result = (client.interceptors.request as any).handlers[0].fulfilled({ data: "foo", url: "/test" });
            expect(result).toMatchObject({
                data: "foo",
            });
        });

        it("onResponseSuccess is called on fulfilled response", () => {
            const result = (client.interceptors.response as any).handlers[0].fulfilled({ data: "foo" });
            expect(result).toEqual({ data: "foo" });
        });

        it("onResponseError is called on rejected response with 401", async () => {
            const rejectError = {
                response: {
                    statusText: "Unauthorized",
                    status: 401,
                    data: { message: "Not authenticated" },
                },
            };

            try {
                await (client.interceptors.response as any).handlers[0].rejected(rejectError);
            } catch (e) {
                expect(e).toEqual(rejectError);
            }

            expect(onUnauthenticated).toHaveBeenCalledTimes(1);
        });
    });
});
