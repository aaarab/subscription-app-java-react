import axios from "axios";
import type { ISubscription } from "../subscription.model";

export class SubscriptionService {
    private resourceUrl = "api/subscriptions";

    public async query(req?: any): Promise<{ data: ISubscription[]; total: number }> {
        const options = {
            params: {
                page: req?.page,
                size: req?.size,
                sort: req?.sort,
            },
        };
        const response = await axios.get<ISubscription[]>(this.resourceUrl, options);
        return {
            data: response.data,
            total: parseInt(response.headers["x-total-count"], 10),
        };
    }

    public async create(subscription: ISubscription): Promise<ISubscription> {
        const response = await axios.post<ISubscription>(this.resourceUrl, subscription);
        return response.data;
    }

    public async cancel(): Promise<void> {
        await axios.post(`${this.resourceUrl}/cancel`);
    }

    public async changePlan(planCode: string): Promise<void> {
        await axios.post(`${this.resourceUrl}/change-plan`, { planCode });
    }
}
