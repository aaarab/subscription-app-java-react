import React from "react";
import { Navigate, type PathRouteProps, useLocation } from "react-router-dom";
import { ProgressSpinner } from "primereact/progressspinner";

import { useAuth } from "app/shared/auth/auth-context";
import ErrorBoundary from "app/layouts/error/error-boundary";

interface IOwnProps extends PathRouteProps {
    hasAnyAuthorities?: string[];
    children: React.ReactNode;
}

export const PrivateRoute = ({ children, hasAnyAuthorities = [], ...rest }: IOwnProps) => {
    const { isAuthenticated, account, loading } = useAuth();
    const pageLocation = useLocation();

    if (!children) {
        throw new Error(`A component needs to be specified for private route for path ${(rest as any).path}`);
    }

    if (loading) {
        return (
            <div className="flex justify-content-center align-items-center min-h-screen">
                <ProgressSpinner />
            </div>
        );
    }

    const isAuthorized = hasAnyAuthority(account?.authorities, hasAnyAuthorities);

    if (isAuthenticated) {
        if (isAuthorized) {
            return <ErrorBoundary>{children}</ErrorBoundary>;
        }

        return (
            <div className="insufficient-authority">
                <div className="alert alert-danger">You are not authorized to access this page.</div>
            </div>
        );
    }
    return (
        <Navigate
            to={{
                pathname: "/sign-in",
                search: pageLocation.search,
            }}
            replace
            state={{ from: pageLocation }}
        />
    );
};

export const hasAnyAuthority = (authorities: string[], hasAnyAuthorities: string[]) => {
    if (authorities && authorities.length !== 0) {
        if (hasAnyAuthorities.length === 0) {
            return true;
        }
        return hasAnyAuthorities.some((auth) => authorities.includes(auth));
    }
    return false;
};

/**
 * Checks authentication before showing the children and redirects to the
 * login page if the user is not authenticated.
 * If hasAnyAuthorities is provided the authorization status is also
 * checked and an error message is shown if the user is not authorized.
 */
export default PrivateRoute;
