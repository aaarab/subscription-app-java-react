import axios from "axios";

export interface IAccount {
    activated?: boolean;
    login?: string;
    email?: string;
    authorities?: string[];
}

export class AccountService {
    private readonly serverApiUrl = "api";

    async getAccount(): Promise<IAccount> {
        const result = await axios.get(`${this.serverApiUrl}/account`);
        return result.data;
    }

    async logout() {
        const res = await axios.post(this.serverApiUrl + "/logout");
        return res.data;
    }
}
