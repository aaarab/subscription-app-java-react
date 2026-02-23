import { describe, it, expect } from "vitest";
import { registerSchema } from "./register-form.service";

describe("RegisterSchema Validation", () => {
    const validData = {
        login: "user_123",
        email: "test@carrefour.com",
        firstName: "John",
        lastName: "Doe",
        planCode: "MONTHLY_STARTER",
        agree: true,
    };

    it("should validate successfully with correct data", () => {
        const result = registerSchema.safeParse(validData);
        expect(result.success).toBe(true);
    });

    describe("Login Field (Regex & Length)", () => {
        it("should fail if login is empty", () => {
            const result = registerSchema.safeParse({ ...validData, login: "" });
            expect(result.success).toBe(false);
            if (!result.success) {
                expect(result.error.issues[0].message).toBe("Username is required");
            }
        });

        it("should fail if login contains invalid characters (e.g., spaces)", () => {
            const result = registerSchema.safeParse({ ...validData, login: "user name" });
            expect(result.success).toBe(false);
            if (!result.success) {
                expect(result.error.issues[0].message).toBe("Username contains invalid characters");
            }
        });

        it("should fail if login exceeds 50 characters", () => {
            const longLogin = "a".repeat(51);
            const result = registerSchema.safeParse({ ...validData, login: longLogin });
            expect(result.success).toBe(false);
            if (!result.success) {
                expect(result.error.issues[0].message).toBe("Username cannot exceed 50 characters");
            }
        });
    });

    describe("Email Field", () => {
        it("should fail if email format is invalid", () => {
            const result = registerSchema.safeParse({ ...validData, email: "not-an-email" });
            expect(result.success).toBe(false);
            if (!result.success) {
                expect(result.error.issues[0].message).toBe("Invalid email format");
            }
        });

        it("should fail if email is shorter than 5 characters", () => {
            const result = registerSchema.safeParse({ ...validData, email: "a@b" });
            expect(result.success).toBe(false);
            if (!result.success) {
                expect(result.error.issues[0].message).toBe("Email is too short");
            }
        });
    });

    describe("Name Fields", () => {
        it("should fail if firstName is missing", () => {
            const result = registerSchema.safeParse({ ...validData, firstName: "" });
            expect(result.success).toBe(false);
            if (!result.success) {
                expect(result.error.issues[0].message).toBe("First name is required");
            }
        });
    });

    describe("Agree Field", () => {
        it("should fail if agree is false", () => {
            const result = registerSchema.safeParse({ ...validData, agree: false });
            expect(result.success).toBe(false);
            if (!result.success) {
                expect(result.error.issues[0].message).toBe("You must accept the terms");
            }
        });
    });
});
