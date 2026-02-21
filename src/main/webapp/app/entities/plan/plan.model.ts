import type { Plan } from "../enumerations/plan.enum";

export interface IPlan {
    code: string;
    name: string;
    price: number;
    currency: string;
    type: Plan;
    features?: string[];
}
