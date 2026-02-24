import React, { Suspense } from "react";
import { Route, Routes, Outlet } from "react-router-dom";

import Home from "./modules/home/home";
import Logout from "./modules/login/logout";
import LoginRedirect from "./modules/login/login-redirect";

import EntitiesRoutes from "app/entities/routes";
import PageNotFound from "app/layouts/error/page-not-found";
import { AUTHORITIES } from "app/config/constants";
import ErrorBoundary from "app/layouts/error/error-boundary";
import { ProgressSpinner } from "primereact/progressspinner";
import PrivateRoute from "app/shared/auth/private-route";
import Pricing from "./modules/pricing/pricing";
import Register from "./modules/register/register";

const LoadingFallback = (
    <div className="flex justify-content-center align-items-center min-h-screen">
        <ProgressSpinner />
    </div>
);

const AppRoutes = () => {
    return (
        <div className="view-routes p-3">
            <Suspense fallback={LoadingFallback}>
                <Routes>
                    <Route
                        element={
                            <ErrorBoundary>
                                <Outlet />
                            </ErrorBoundary>
                        }
                    >
                        <Route index element={<Home />} />
                        <Route path="logout" element={<Logout />} />
                        <Route path="sign-in" element={<LoginRedirect />} />
                        <Route path="pricing" element={<Pricing />} />
                        <Route path="register" element={<Register />} />

                        {/* Entities Routes with User Guard */}
                        <Route
                            path="/*"
                            element={
                                <PrivateRoute hasAnyAuthorities={[AUTHORITIES.USER]}>
                                    <EntitiesRoutes />
                                </PrivateRoute>
                            }
                        />

                        <Route path="*" element={<PageNotFound />} />
                    </Route>
                </Routes>
            </Suspense>
        </div>
    );
};

export default AppRoutes;
