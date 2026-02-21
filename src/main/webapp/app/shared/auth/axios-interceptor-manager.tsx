import { useEffect } from "react";
import { useAuth } from "./auth-context";
import setupAxiosInterceptors from "app/config/axios-interceptor";

const AxiosInterceptorManager = () => {
    const { logout } = useAuth();

    useEffect(() => {
        const cleanup = setupAxiosInterceptors(() => {
            logout();
        });

        return () => cleanup?.();
    }, [logout]);

    return null;
};

export default AxiosInterceptorManager;
