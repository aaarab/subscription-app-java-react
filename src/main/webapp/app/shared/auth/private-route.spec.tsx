import { MemoryRouter, Route, Routes } from "react-router-dom";
import { render, screen } from "@testing-library/react";
import { describe, it, expect, vi } from "vitest";

import { AUTHORITIES } from "app/config/constants";
import PrivateRoute, { hasAnyAuthority } from "./private-route";

const TestComp = () => <div>Test</div>;

// Mock useAuth
const mockUseAuth = vi.fn();
vi.mock("app/shared/auth/auth-context", () => ({
    useAuth: () => mockUseAuth(),
}));

describe("private-route component", () => {
    const wrapper = (Elem: React.JSX.Element, authState: any) => {
        mockUseAuth.mockReturnValue(authState);
        return render(<MemoryRouter>{Elem}</MemoryRouter>);
    };

    it("Should throw error when falsy children are provided", () => {
        const originalError = console.error;
        console.error = vi.fn();
        expect(() =>
            wrapper(<PrivateRoute>{null}</PrivateRoute>, {
                isAuthenticated: true,
                loading: false,
                account: {
                    authorities: [],
                },
            }),
        ).toThrow(Error);
        console.error = originalError;
    });

    it("Should render an error message when the user has no authorities", () => {
        wrapper(
            <PrivateRoute>
                <TestComp />
            </PrivateRoute>,
            {
                isAuthenticated: true,
                loading: false,
                account: {
                    authorities: [],
                },
            },
        );
        expect(screen.getByText(/You are not authorized/)).toBeInTheDocument();
    });

    it("Should render a route for the component provided when authenticated", () => {
        wrapper(
            <PrivateRoute>
                <TestComp />
            </PrivateRoute>,
            {
                isAuthenticated: true,
                loading: false,
                account: {
                    authorities: ["ADMIN"],
                },
            },
        );
        expect(screen.getByText("Test")).toBeInTheDocument();
    });

    it("Should redirect when not authenticated", () => {
        wrapper(
            <Routes>
                <Route
                    path="/"
                    element={
                        <PrivateRoute>
                            <TestComp />
                        </PrivateRoute>
                    }
                />
                <Route path="/sign-in" element={<div>Login</div>} />
            </Routes>,
            {
                isAuthenticated: false,
                loading: false,
                account: {
                    authorities: ["ADMIN"],
                },
            },
        );
        expect(screen.queryByText("Test")).not.toBeInTheDocument();
        expect(screen.getByText("Login")).toBeInTheDocument();
    });
});

describe("hasAnyAuthority", () => {
    it("Should return false when authorities is invalid", () => {
        expect(hasAnyAuthority(undefined as any, undefined as any)).toEqual(false);
        expect(hasAnyAuthority(null as any, [])).toEqual(false);
        expect(hasAnyAuthority([], [])).toEqual(false);
        expect(hasAnyAuthority([], [AUTHORITIES.USER])).toEqual(false);
    });

    it("Should return true when authorities is valid and hasAnyAuthorities is empty", () => {
        expect(hasAnyAuthority([AUTHORITIES.USER], [])).toEqual(true);
    });

    it("Should return true when authorities is valid and hasAnyAuthorities contains an authority", () => {
        expect(hasAnyAuthority([AUTHORITIES.USER], [AUTHORITIES.USER])).toEqual(true);
        expect(hasAnyAuthority([AUTHORITIES.USER, AUTHORITIES.ADMIN], [AUTHORITIES.USER])).toEqual(true);
        expect(hasAnyAuthority([AUTHORITIES.USER, AUTHORITIES.ADMIN], [AUTHORITIES.USER, AUTHORITIES.ADMIN])).toEqual(
            true,
        );
        expect(hasAnyAuthority([AUTHORITIES.USER, AUTHORITIES.ADMIN], [AUTHORITIES.USER, "ROLEADMIN"])).toEqual(true);
        expect(hasAnyAuthority([AUTHORITIES.USER, AUTHORITIES.ADMIN], [AUTHORITIES.ADMIN])).toEqual(true);
    });

    it("Should return false when authorities is valid and hasAnyAuthorities does not contain an authority", () => {
        expect(hasAnyAuthority([AUTHORITIES.USER], [AUTHORITIES.ADMIN])).toEqual(false);
        expect(hasAnyAuthority([AUTHORITIES.USER, AUTHORITIES.ADMIN], ["ROLE_USERSS"])).toEqual(false);
        expect(hasAnyAuthority([AUTHORITIES.USER, AUTHORITIES.ADMIN], ["ROLEUSER", "ROLEADMIN"])).toEqual(false);
    });
});
