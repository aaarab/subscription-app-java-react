import React from "react";
import { MemoryRouter, Route } from "react-router-dom";
import { render, screen } from "@testing-library/react";
import { describe, it, expect, beforeEach, vi } from "vitest";

import ErrorBoundaryRoutes from "./error-boundary-routes";

const ErrorComp = () => {
    throw new Error("test");
};

const NoErrorComp = () => {
    return <div>No error</div>;
};

describe("error-boundary-routes component", () => {
    beforeEach(() => {
        // ignore console errors
        vi.spyOn(console, "error").mockImplementation(() => {});
    });

    it("Should render fallback component when an uncaught error is thrown in route", () => {
        render(
            <MemoryRouter>
                <ErrorBoundaryRoutes>
                    <Route path="*" element={<ErrorComp />} />
                </ErrorBoundaryRoutes>
            </MemoryRouter>,
        );
        expect(screen.getByText("Oops! Something went wrong")).toBeInTheDocument();
    });

    it("Should not render fallback component when route with uncaught error is not matched", () => {
        render(
            <MemoryRouter initialEntries={["/path"]}>
                <ErrorBoundaryRoutes>
                    <Route path="/path" element={<NoErrorComp />} />
                    <Route path="*" element={<ErrorComp />} />
                </ErrorBoundaryRoutes>
            </MemoryRouter>,
        );
        expect(screen.getByText("No error")).toBeInTheDocument();
    });

    it("Should not render fallback component when no uncaught error is thrown", () => {
        render(
            <MemoryRouter>
                <ErrorBoundaryRoutes>
                    <Route path="*" element={<NoErrorComp />} />
                </ErrorBoundaryRoutes>
            </MemoryRouter>,
        );
        expect(screen.getByText("No error")).toBeInTheDocument();
    });
});
