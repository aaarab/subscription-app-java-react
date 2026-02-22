import type { RegisterForm } from "./register";
import axios from "axios";

export class RegisterService {
    private readonly serverApiUrl = "api/register";

    async register(data: Omit<RegisterForm, "agree">): Promise<void> {
        await axios.post(this.serverApiUrl, data);
    }
}
