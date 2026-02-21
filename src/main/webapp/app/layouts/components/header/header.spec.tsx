import React from "react";
import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { describe, it, expect, vi } from "vitest";
import Header from "./header";

// Mock dependencies to isolate Header tests
vi.mock("../menus", () => ({
    AccountMenu: ({ isAuthenticated }: { isAuthenticated: boolean }) => (
        <div data-testid="account-menu">{isAuthenticated ? "Authenticated" : "Guest"}</div>
    ),
    EntitiesMenu: () => <div data-testid="entities-menu">EntitiesMenu</div>,
}));

vi.mock("./header-components", () => ({
    Brand: () => <div data-testid="brand">Brand</div>,
}));

describe("Header Component", () => {
    const renderHeader = (isAuthenticated: boolean, isAdmin: boolean) => {
        return render(
            <MemoryRouter>
                <Header isAuthenticated={isAuthenticated} isAdmin={isAdmin} />
            </MemoryRouter>,
        );
    };

    it("renders Brand", () => {
        renderHeader(false, false);
        expect(screen.getByTestId("brand")).toBeInTheDocument();
    });

    it("renders AccountMenu with guest state when not authenticated", () => {
        renderHeader(false, false);
        expect(screen.getByTestId("account-menu")).toHaveTextContent("Guest");
    });

    it("renders AccountMenu with authenticated state when authenticated", () => {
        renderHeader(true, false);
        expect(screen.getByTestId("account-menu")).toHaveTextContent("Authenticated");
    });

    it("does not render EntitiesMenu when not authenticated", () => {
        renderHeader(false, false);
        expect(screen.queryByTestId("entities-menu")).not.toBeInTheDocument();
    });

    it("renders EntitiesMenu when authenticated", () => {
        renderHeader(true, false);
        // EntitiesMenu is passed as a template to Menubar, so it should be rendered
        expect(screen.getByTestId("entities-menu")).toBeInTheDocument();
    });

    it("renders the progress bar hidden by default", () => {
        const { container } = renderHeader(false, false);
        const progressBar = container.querySelector(".loading-bar");
        expect(progressBar).toBeInTheDocument();
        expect(progressBar).toHaveStyle({ display: "none" });
    });
});
