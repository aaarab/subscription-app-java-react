import React, { useMemo } from "react";
import { Outlet, useLocation } from "react-router-dom";
import Header from "./components/header/header";
import Footer from "./components/footer/footer";
import { getLayoutByUrl } from "./layout";
import { useAuth } from "app/shared/auth/auth-context";
import { hasAnyAuthority } from "app/shared/auth/private-route";
import { AUTHORITIES } from "app/config/constants";

export const Layout: React.FC = () => {
    const location = useLocation();

    const { isAuthenticated, account } = useAuth();
    const isAdmin = hasAnyAuthority(account?.authorities, [AUTHORITIES.ADMIN]);

    const config = useMemo(() => getLayoutByUrl(location.pathname), [location.pathname]);

    return (
        <div className="flex flex-column min-h-screen w-full">
            {config.appHeaderDisplay && (
                <header className="flex-none">
                    <Header isAuthenticated={isAuthenticated} isAdmin={isAdmin} />
                </header>
            )}

            <main className="flex-grow-1 p-3 md:p-5 surface-ground">
                <div className="mx-auto w-full" style={{ maxWidth: "1400px" }}>
                    <Outlet />
                </div>
            </main>

            {config.appFooterDisplay && (
                <footer className="flex-none mt-auto">
                    <Footer />
                </footer>
            )}
        </div>
    );
};
