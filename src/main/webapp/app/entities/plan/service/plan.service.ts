import axios from "axios";
import type { IPlan } from "../plan.model";

export class PlanService {
    private readonly serverApiUrl = "api/plans";

    async query(): Promise<IPlan[]> {
        const response = await axios.get<IPlan[]>(this.serverApiUrl);
        return response.data;
    }
}
