import { z } from "zod";

export type SubscriptionForm = z.infer<typeof subscriptionSchema>;

export const subscriptionSchema = z.object({
    id: z.number().optional(),
    planCode: z.string().min(1, "Plan is required"),
});
