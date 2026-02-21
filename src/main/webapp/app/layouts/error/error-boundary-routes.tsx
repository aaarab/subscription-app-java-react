import React from "react";
import { Outlet, Route, Routes, type RoutesProps } from "react-router-dom";
import ErrorBoundary from "app/layouts/error/error-boundary";

const ErrorBoundaryRoutes = ({ children }: RoutesProps) => {
    return (
        <Routes>
            <Route
                element={
                    <ErrorBoundary>
                        <Outlet />
                    </ErrorBoundary>
                }
            >
                {children}
            </Route>
        </Routes>
    );
};

export default ErrorBoundaryRoutes;
