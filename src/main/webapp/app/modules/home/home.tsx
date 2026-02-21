import React, { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "app/shared/auth/auth-context";
import { getLoginUrl } from "app/shared/util/url-utils";
import { useLocation } from "react-router-dom";

export const Home = () => {
    const { account, isAuthenticated } = useAuth();
    const navigate = useNavigate();
    const pageLocation = useLocation();

    useEffect(() => {
        if (!isAuthenticated) {
            navigate(getLoginUrl(), { state: { from: pageLocation } });
        }
    }, [isAuthenticated, navigate]);

    if (!isAuthenticated) {
        return null;
    }

    return (
        <div className="flex justify-content-center align-items-center min-h-screen">
            <div className="surface-card p-5 shadow-2 border-round text-center">
                <h1 className="text-900 font-bold text-5xl mb-3">Welcome Home!</h1>
                <p className="text-600 text-xl">Hello, {account.login}. You are successfully authenticated.</p>
            </div>
        </div>
    );
};

export default Home;
