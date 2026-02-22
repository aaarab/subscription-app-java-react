import { LOGIN_REGEX } from "app/config/constants";
import { z } from "zod";

export const registerSchema = z.object({
    login: z
        .string()
        .min(1, "Username is required")
        .max(50, "Username cannot exceed 50 characters")
        .regex(LOGIN_REGEX, "Username contains invalid characters"),

    email: z
        .string()
        .min(1, "Email is required")
        .min(5, "Email is too short")
        .max(254, "Email is too long")
        .email("Invalid email format"),

    firstName: z.string().min(1, "First name is required").max(50, "First name is too long"),

    lastName: z.string().min(1, "Last name is required").max(50, "Last name is too long"),

    planCode: z.string().min(1, "Plan is required"),

    agree: z.literal(true, {
        invalid_type_error: "You must accept the terms",
        message: "You must accept the terms",
    }),
});

export type RegisterForm = z.infer<typeof registerSchema>;
