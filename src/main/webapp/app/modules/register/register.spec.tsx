import React from "react";
import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { describe, it, expect, vi, beforeEach } from "vitest";
import Register from "./register";
import { PlanService } from "app/entities/plan/service/plan.service";
import { RegisterService } from "./register.service";
import { MemoryRouter, Route, Routes } from "react-router-dom";

vi.mock("app/entities/plan/service/plan.service");
vi.mock("./register.service");

describe("Register Component", () => {
    let planServiceMock: any;
    let registerServiceMock: any;

    const mockPlans = [
        { code: "MONTHLY", name: "Monthly Plan", price: 10, currency: "EUR", type: "MONTHLY" },
        { code: "YEARLY", name: "Yearly Plan", price: 100, currency: "EUR", type: "YEARLY" },
    ];

    beforeEach(() => {
        vi.clearAllMocks();

        planServiceMock = {
            query: vi.fn().mockResolvedValue(mockPlans),
        };
        (PlanService as any).mockImplementation(function () {
            return planServiceMock;
        });

        registerServiceMock = {
            register: vi.fn().mockResolvedValue({}),
        };
        (RegisterService as any).mockImplementation(function () {
            return registerServiceMock;
        });
    });

    const renderRegister = (initialUrl = "/register") => {
        return render(
            <MemoryRouter initialEntries={[initialUrl]}>
                <Routes>
                    <Route path="/register" element={<Register />} />
                </Routes>
            </MemoryRouter>,
        );
    };

    it("should render the registration form", async () => {
        renderRegister();

        expect(screen.getByText("Create Account")).toBeInTheDocument();
        expect(screen.getByPlaceholderText("Choose a username")).toBeInTheDocument();
        expect(screen.getByPlaceholderText("Email address")).toBeInTheDocument();

        await waitFor(() => expect(planServiceMock.query).toHaveBeenCalled());
    });

    it("should validate required fields", async () => {
        renderRegister();

        const submitBtn = screen.getByText("REGISTER");
        fireEvent.click(submitBtn);

        await waitFor(() => {
            expect(screen.getByText("Username is required")).toBeInTheDocument();
            expect(screen.getByText("Email is required")).toBeInTheDocument();
            expect(screen.getByText("First name is required")).toBeInTheDocument();
            expect(screen.getByText("Last name is required")).toBeInTheDocument();
            expect(screen.getByText("Plan is required")).toBeInTheDocument();
            expect(screen.getByText("You must accept the terms")).toBeInTheDocument();
        });
    });

    it("should submit the form successfully", async () => {
        renderRegister("/register?code=MONTHLY");
        await waitFor(() => expect(planServiceMock.query).toHaveBeenCalled());

        fireEvent.change(screen.getByPlaceholderText("Choose a username"), { target: { value: "johndoe" } });
        fireEvent.change(screen.getByPlaceholderText("Email address"), { target: { value: "john@example.com" } });
        fireEvent.change(screen.getByPlaceholderText("First Name"), { target: { value: "John" } });
        fireEvent.change(screen.getByPlaceholderText("Last Name"), { target: { value: "Doe" } });

        // Click the checkbox (using hidden: true to find the input if PrimeReact hides it)
        const checkbox = screen.getByRole("checkbox", { hidden: true });
        fireEvent.click(checkbox);

        const submitBtn = screen.getByText("REGISTER");
        fireEvent.click(submitBtn);

        await waitFor(() => {
            expect(registerServiceMock.register).toHaveBeenCalledWith({
                login: "johndoe",
                email: "john@example.com",
                firstName: "John",
                lastName: "Doe",
                planCode: "MONTHLY",
            });
        });

        expect(screen.getByText("Registration saved! Check your email.")).toBeInTheDocument();
    });

    it("should handle username already used error", async () => {
        renderRegister("/register?code=MONTHLY");
        await waitFor(() => expect(planServiceMock.query).toHaveBeenCalled());

        registerServiceMock.register.mockRejectedValue({
            response: {
                status: 400,
                data: { type: "https://www.devoteam.tech/problem/login-already-used" },
            },
        });

        fireEvent.change(screen.getByPlaceholderText("Choose a username"), { target: { value: "existinguser" } });
        fireEvent.change(screen.getByPlaceholderText("Email address"), { target: { value: "new@example.com" } });
        fireEvent.change(screen.getByPlaceholderText("First Name"), { target: { value: "John" } });
        fireEvent.change(screen.getByPlaceholderText("Last Name"), { target: { value: "Doe" } });

        const checkbox = screen.getByRole("checkbox", { hidden: true });
        fireEvent.click(checkbox);

        fireEvent.click(screen.getByText("REGISTER"));

        await waitFor(() => {
            expect(screen.getByText("Username is already in use!")).toBeInTheDocument();
        });
    });
});
