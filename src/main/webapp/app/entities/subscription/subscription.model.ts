import type { SubscriptionStatus } from "../enumerations/subscription-status.enum";

export interface ISubscription {
    id?: number;
    startDate?: string;
    endDate?: string;
    status?: SubscriptionStatus;
    userId?: string;
    userLogin?: string;
    planCode?: string;
    planName?: string;
}

export const defaultValue: Readonly<ISubscription> = {};
