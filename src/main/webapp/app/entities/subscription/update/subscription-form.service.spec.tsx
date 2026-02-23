import { describe, it, expect } from "vitest";
import { subscriptionSchema } from "./subscription-form.service";

describe("subscriptionSchema", () => {
    it("should validate a valid subscription form", () => {
        const validForm = {
            planCode: "MONTHLY",
        };
        const result = subscriptionSchema.safeParse(validForm);
        expect(result.success).toBe(true);
    });

    it("should validate a valid subscription form with id", () => {
        const validForm = {
            id: 1,
            planCode: "ANNUAL",
        };
        const result = subscriptionSchema.safeParse(validForm);
        expect(result.success).toBe(true);
    });

    it("should invalidate an empty planCode", () => {
        const invalidForm = {
            planCode: "",
        };
        const result = subscriptionSchema.safeParse(invalidForm);
        expect(result.success).toBe(false);
        if (!result.success) {
            expect(result.error.issues[0].message).toBe("Plan is required");
        }
    });
});
