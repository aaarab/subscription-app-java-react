import React, { useLayoutEffect } from "react";
import { useAuth } from "app/shared/auth/auth-context";

export const Logout = () => {
    const { logout, logoutUrl, isAuthenticated } = useAuth();

    useLayoutEffect(() => {
        logout();
    }, [logout]);

    useLayoutEffect(() => {
        if (logoutUrl) {
            window.location.href = logoutUrl;
        } else if (!isAuthenticated) {
            window.location.href = "/";
        }
    }, [logoutUrl, isAuthenticated]);

    return (
        <div className="p-5">
            <h4>Logged out successfully!</h4>
        </div>
    );
};

export default Logout;
