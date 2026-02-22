import React, { createContext, useContext, useState, useEffect, useMemo, useCallback, type ReactNode } from "react";
import { AccountService, type IAccount } from "app/shared/service/account.service";

interface AuthContextType {
    isAuthenticated: boolean;
    account: any;
    loading: boolean;
    logoutUrl: string | null;
    fetchAccount: () => Promise<void>;
    logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);
const accountService = new AccountService();

export const AuthProvider = ({ children }: { children: ReactNode }) => {
    const [isAuthenticated, setIsAuthenticated] = useState<boolean>(false);
    const [account, setAccount] = useState<IAccount | null>(null);
    const [loading, setLoading] = useState<boolean>(true);
    const [logoutUrl, setLogoutUrl] = useState<string | null>(null);

    const fetchAccount = useCallback(async () => {
        try {
            const data: IAccount = await accountService.getAccount();

            if (data) {
                setAccount(data);
                setIsAuthenticated(true);
            } else {
                setAccount(null);
                setIsAuthenticated(false);
            }
        } catch (error) {
            setAccount(null);
            setIsAuthenticated(false);
        } finally {
            setLoading(false);
        }
    }, []);

    const logout = useCallback(async () => {
        try {
            const response = await accountService.logout();
            setLogoutUrl(response.logoutUrl);
            setAccount(null);
            setIsAuthenticated(false);
        } catch (error) {
            console.error("Logout failed:", error);
        }
    }, []);

    useEffect(() => {
        fetchAccount();
    }, [fetchAccount]);

    const value = useMemo(
        () => ({
            isAuthenticated,
            account,
            loading,
            logoutUrl,
            fetchAccount,
            logout,
        }),
        [isAuthenticated, account, loading, logoutUrl, fetchAccount, logout],
    );

    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = () => {
    const context = useContext(AuthContext);
    if (context === undefined) {
        throw new Error("useAuth must be used within an AuthProvider");
    }
    return context;
};
