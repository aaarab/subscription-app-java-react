import React from "react";
import { useAuth } from "app/shared/auth/auth-context";

export const Home = () => {
    const { account, isAuthenticated, loading } = useAuth();

    if (loading) {
        return <div className="">Loading...</div>;
    }

    return (
        <div className="flex justify-content-center align-items-center min-h-screen">
            <div className="surface-card p-5 shadow-2 border-round text-center">
                <h1 className="text-900 font-bold text-5xl mb-3">
                    Welcome {isAuthenticated ? "Home" : "to Carrefour Kata"}!
                </h1>
                {isAuthenticated && account ? (
                    <p className="text-600 text-xl">Hello, {account.login}. You are successfully authenticated.</p>
                ) : (
                    <p className="text-600 text-xl">Please sign in to continue.</p>
                )}
            </div>
        </div>
    );
};

export default Home;
