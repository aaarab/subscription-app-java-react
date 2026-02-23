import React, { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { Button } from "primereact/button";
import { Dropdown } from "primereact/dropdown";
import { Message } from "primereact/message";
import { classNames } from "primereact/utils";
import { useForm, Controller } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { SubscriptionService } from "../service/subscription.service";
import { PlanService } from "app/entities/plan/service/plan.service";
import { useNotification } from "app/shared/auth/notification-context";
import type { IPlan } from "app/entities/plan/plan.model";
import { subscriptionSchema, type SubscriptionForm } from "./subscription-form.service";

interface SubscriptionUpdateProps {
    onSuccess?: () => void;
    onCancel?: () => void;
}

const SubscriptionUpdate = ({ onSuccess, onCancel }: SubscriptionUpdateProps) => {
    const navigate = useNavigate();
    const { id } = useParams<"id">();
    const isNew = id === undefined;

    const [plans, setPlans] = useState<IPlan[]>([]);
    const [isSaving, setIsSaving] = useState(false);

    const subscriptionService = new SubscriptionService();
    const planService = new PlanService();
    const { showSuccess, showError } = useNotification();

    const {
        control,
        handleSubmit,
        formState: { errors },
    } = useForm<SubscriptionForm>({
        resolver: zodResolver(subscriptionSchema),
        defaultValues: {
            planCode: "",
        },
    });

    useEffect(() => {
        planService.query().then((data) => setPlans(data));
    }, []);

    const saveEntity = async (values: SubscriptionForm) => {
        setIsSaving(true);
        const entity = {
            ...values,
        };

        try {
            await subscriptionService.create(entity);
            showSuccess("Subscription saved successfully");
            if (onSuccess) {
                onSuccess();
            } else {
                navigate("/subscription");
            }
        } catch (error) {
            showError("Failed to save subscription");
        } finally {
            setIsSaving(false);
        }
    };

    return (
        <div className="grid justify-content-center">
            <div className="col-12 md:col-8">
                <div className="card">
                    {!onSuccess && <h5>{isNew ? "Create Subscription" : "Edit Subscription"}</h5>}
                    <form onSubmit={handleSubmit(saveEntity)} className="flex flex-column gap-4">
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

                        <div className="flex justify-content-end gap-2">
                            <Button
                                label="Close"
                                icon="pi pi-times"
                                type="button"
                                className="p-button-outlined"
                                onClick={() => (onCancel ? onCancel() : navigate("/subscription"))}
                            />
                            <Button label="Save" icon="pi pi-check" type="submit" loading={isSaving} data-cy="submit" />
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default SubscriptionUpdate;
