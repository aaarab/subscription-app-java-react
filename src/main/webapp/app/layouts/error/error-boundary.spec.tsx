import React from "react";
import { render } from "@testing-library/react";
import { describe, it, expect, beforeEach, vi } from "vitest";

import ErrorBoundary from "./error-boundary";

const ErrorComp = () => {
    throw new Error("test");
};

describe("error component", () => {
    beforeEach(() => {
        // ignore console and jsdom errors
        vi.spyOn(console, "error").mockImplementation(() => {});
    });

    it("Should throw an error when component is not enclosed in Error Boundary", () => {
        expect(() => render(<ErrorComp />)).toThrow(Error);
    });

    it("Should call Error Boundary componentDidCatch method", () => {
        const spy = vi.spyOn(ErrorBoundary.prototype, "componentDidCatch");
        render(
            <ErrorBoundary>
                <ErrorComp />
            </ErrorBoundary>,
        );
        expect(spy).toHaveBeenCalled();
    });
});
