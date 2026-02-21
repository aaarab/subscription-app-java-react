import React, { createContext, useContext, useState, useMemo, useCallback, type ReactNode } from "react";

interface AuthContextType {
    isAuthenticated: boolean;
    account: any;
    loading: boolean;
    logoutUrl: string | null;
    fetchAccount: () => Promise<void>;
    logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider = ({ children }: { children: ReactNode }) => {
    const [isAuthenticated, setIsAuthenticated] = useState<boolean>(false);
    const [account, setAccount] = useState<any>(null);
    const [loading, setLoading] = useState<boolean>(false);
    const [logoutUrl, setLogoutUrl] = useState<string | null>(null);

    // TODO: Integrate AccountService to replace mock state with real server data.
    const fetchAccount = useCallback(async () => {
        console.log("fetchAccount called (Mock Mode)");
    }, []);

    const logout = useCallback(async () => {
        setAccount({});
        setIsAuthenticated(false);
        setLogoutUrl("/");
        console.log("User logged out (Mock Mode)");
    }, []);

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
