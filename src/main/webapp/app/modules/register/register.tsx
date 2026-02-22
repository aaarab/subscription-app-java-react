import React, { useEffect, useState } from "react";
import { useForm, Controller } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useSearchParams, Link } from "react-router-dom";
import { InputText } from "primereact/inputtext";
import { Button } from "primereact/button";
import { Message } from "primereact/message";
import { Checkbox } from "primereact/checkbox";
import { Dropdown } from "primereact/dropdown";
import { classNames } from "primereact/utils";
import { PlanService } from "app/entities/plan/service/plan.service";
import type { IPlan } from "app/entities/plan/plan.model";
import { RegisterService } from "./register.service";
import {
    EMAIL_ALREADY_USED_TYPE,
    LOGIN_ALREADY_USED_TYPE,
    ACCOUNT_PENDING_ACTIVATION_TYPE,
} from "app/config/error.constants";
import { registerSchema, type RegisterForm } from "./register-form.service";

const Register = () => {
    const [searchParams] = useSearchParams();
    const [success, setSuccess] = useState(false);
    const [errorEmailExists, setErrorEmailExists] = useState(false);
    const [error, setError] = useState(false);
    const [errorUserNameExists, setErrorUserNameExists] = useState(false);
    const [errorAccountPendingActivation, setErrorAccountPendingActivation] = useState(false);

    const [isSaving, setIsSaving] = useState(false);
    const [plans, setPlans] = useState<IPlan[]>([]);

    const planService = new PlanService();
    const registerService = new RegisterService();

    const {
        control,
        handleSubmit,
        setValue,
        formState: { errors, touchedFields },
    } = useForm<RegisterForm>({
        resolver: zodResolver(registerSchema),
        mode: "onTouched",
        defaultValues: { login: "", email: "", firstName: "", lastName: "", planCode: "", agree: false },
    });

    useEffect(() => {
        planService.query().then((data) => setPlans(data));
    }, []);

    useEffect(() => {
        const codeFromUrl = searchParams.get("code");
        if (codeFromUrl) {
            setValue("planCode", codeFromUrl);
        }
    }, [searchParams, setValue]);

    const onSubmit = async (data: RegisterForm) => {
        setIsSaving(true);
        setError(false);
        setErrorUserNameExists(false);
        setErrorEmailExists(false);
        setErrorAccountPendingActivation(false);
        const formValue: Omit<RegisterForm, "agree"> = {
            firstName: data.firstName,
            lastName: data.lastName,
            login: data.login,
            email: data.email,
            planCode: data.planCode,
        };
        try {
            await registerService.register(formValue);
            setSuccess(true);
        } catch (response: any) {
            const { status, data: errorData } = response.response;

            if (status === 400 && errorData?.type === LOGIN_ALREADY_USED_TYPE) {
                setErrorUserNameExists(true);
            } else if (status === 400 && errorData?.type === EMAIL_ALREADY_USED_TYPE) {
                setErrorEmailExists(true);
            } else if (status === 400 && errorData?.type === ACCOUNT_PENDING_ACTIVATION_TYPE) {
                setErrorAccountPendingActivation(true);
            } else {
                setError(true);
            }
        } finally {
            setIsSaving(false);
        }
    };

    return (
        <div className="registration-container flex justify-content-center align-items-center min-h-screen">
            <div className="glass-card p-5 shadow-8 w-full md:w-8 lg:w-6 mx-3">
                <div className="text-center mb-5">
                    <h1 className="font-bold m-0 uppercase tracking-wider ">Create Account</h1>
                </div>

                {errorAccountPendingActivation && (
                    <Message
                        severity="error"
                        text="Account found! We've already sent the activation link to your email. Please check your inbox."
                        className="w-full mb-3"
                    />
                )}
                {errorUserNameExists && (
                    <Message severity="error" text="Username is already in use!" className="w-full mb-3" />
                )}

                {error && (
                    <Message
                        severity="error"
                        text="Registration failed! Please try again later."
                        className="w-full mb-3"
                    />
                )}
                {errorEmailExists && (
                    <Message severity="error" text="Email is already in use!" className="w-full mb-3" />
                )}

                {success ? (
                    <Message severity="success" text="Registration saved! Check your email." className="w-full mb-3" />
                ) : (
                    <form onSubmit={handleSubmit(onSubmit)} className="flex flex-column gap-4">
                        <div className="flex flex-column gap-2">
                            <label htmlFor="login" className="font-bold label-asterisk">
                                Username
                            </label>
                            <span className="p-input-icon-left w-full">
                                <Controller
                                    name="login"
                                    control={control}
                                    render={({ field, fieldState }) => (
                                        <InputText
                                            {...field}
                                            id="login"
                                            placeholder="Choose a username"
                                            data-cy="login"
                                            className={classNames("glass-input w-full", {
                                                "p-invalid": fieldState.invalid,
                                            })}
                                        />
                                    )}
                                />
                            </span>
                            {errors.login && (
                                <Message severity="error" text={errors.login.message} className="glass-error" />
                            )}
                        </div>

                        <div className="flex flex-column gap-2">
                            <label htmlFor="email" className="font-bold label-asterisk">
                                Email
                            </label>
                            <span className="p-input-icon-left w-full">
                                <Controller
                                    name="email"
                                    control={control}
                                    render={({ field, fieldState }) => (
                                        <InputText
                                            {...field}
                                            type="email"
                                            placeholder="Email address"
                                            data-cy="email"
                                            className={classNames("glass-input w-full", {
                                                "p-invalid": fieldState.invalid,
                                            })}
                                        />
                                    )}
                                />
                            </span>
                            {errors.email && (
                                <Message severity="error" text={errors.email.message} className="glass-error" />
                            )}
                        </div>

                        <div className="flex flex-column md:flex-row gap-3">
                            <div className="flex-1 flex flex-column gap-2">
                                <label htmlFor="firstName" className="font-bold label-asterisk">
                                    First Name
                                </label>
                                <Controller
                                    name="firstName"
                                    control={control}
                                    render={({ field, fieldState }) => (
                                        <InputText
                                            {...field}
                                            id="firstName"
                                            placeholder="First Name"
                                            data-cy="firstName"
                                            className={classNames("glass-input w-full", {
                                                "p-invalid": fieldState.invalid,
                                            })}
                                        />
                                    )}
                                />
                                {errors.firstName && (
                                    <Message
                                        severity="error"
                                        icon="pi pi-times-circle"
                                        text={errors.firstName.message}
                                    />
                                )}
                            </div>

                            <div className="flex-1 flex flex-column gap-2">
                                <label htmlFor="lastName" className="font-bold label-asterisk">
                                    Last Name
                                </label>
                                <Controller
                                    name="lastName"
                                    control={control}
                                    render={({ field, fieldState }) => (
                                        <InputText
                                            {...field}
                                            id="lastName"
                                            placeholder="Last Name"
                                            data-cy="lastName"
                                            className={classNames("glass-input w-full", {
                                                "p-invalid": fieldState.invalid,
                                            })}
                                        />
                                    )}
                                />
                                {errors.lastName && (
                                    <Message
                                        severity="error"
                                        icon="pi pi-times-circle"
                                        text={errors.lastName.message}
                                    />
                                )}
                            </div>
                        </div>

                        <div className="flex flex-column gap-2">
                            <label htmlFor="planCode" className="font-bold label-asterisk">
                                Plan
                            </label>
                            <Controller
                                name="planCode"
                                control={control}
                                render={({ field, fieldState }) => (
                                    <Dropdown
                                        id="planCode"
                                        value={field.value}
                                        onChange={(e) => field.onChange(e.value)}
                                        options={plans}
                                        optionLabel="name"
                                        optionValue="code"
                                        placeholder="Select a Plan"
                                        className={classNames("glass-input w-full", {
                                            "p-invalid": fieldState.invalid,
                                        })}
                                        data-cy="planCode"
                                    />
                                )}
                            />
                            {errors.planCode && (
                                <Message severity="error" text={errors.planCode.message} className="glass-error" />
                            )}
                        </div>

                        <div className="flex align-items-center gap-2 px-1 mt-2">
                            <Controller
                                name="agree"
                                control={control}
                                render={({ field }) => (
                                    <Checkbox
                                        inputId="agree"
                                        checked={field.value}
                                        onChange={(e) => field.onChange(e.checked)}
                                        data-cy="agree"
                                        className="glass-checkbox"
                                    />
                                )}
                            />
                            <label htmlFor="agree" className="label-asterisk text-sm cursor-pointer">
                                I accept the{" "}
                                <Link to="/privacy" target="_blank" className="text-cyan-300 font-medium underline">
                                    Terms & Conditions
                                </Link>
                            </label>
                        </div>
                        {errors.agree && (
                            <Message severity="error" icon="pi pi-times-circle" text={errors.agree.message} />
                        )}

                        <Button
                            label="REGISTER"
                            type="submit"
                            loading={isSaving}
                            data-cy="submit"
                            className="w-full glass-btn font-bold text-lg mt-2"
                        />

                        <div className="text-center mt-2">
                            <span className="text-sm">Already have an account? </span>
                            <Link
                                to="/sign-in"
                                className="text-cyan-300 text-sm font-medium no-underline hover:underline"
                            >
                                Log in
                            </Link>
                        </div>
                    </form>
                )}
            </div>
        </div>
    );
};

export default Register;
