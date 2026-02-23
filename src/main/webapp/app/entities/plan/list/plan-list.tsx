import type { IPlan } from "app/entities/plan/plan.model";
import { PlanService } from "app/entities/plan/service/plan.service";
import { Button } from "primereact/button";
import { Card } from "primereact/card";
import React, { useEffect, useState } from "react";

const planService = new PlanService();

interface PlanListProps {
    onPlanSelect: (plan: IPlan) => void;
    buttonLabel?: string;
}

export const PlanList: React.FC<PlanListProps> = ({ onPlanSelect, buttonLabel = "Start now" }) => {
    const [plans, setPlans] = useState<IPlan[]>([]);
    const [loading, setLoading] = useState<boolean>(true);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        const fetchPlans = async () => {
            try {
                setLoading(true);
                const data = await planService.query();
                setPlans(data);
                setError(null);
            } catch (err) {
                console.error("Error fetching plans:", err);
                setError("Failed to load plans. Please try again later.");
            } finally {
                setLoading(false);
            }
        };

        fetchPlans();
    }, []);

    if (loading) return <div>Loading plans...</div>;
    if (error)
        return (
            <div style={{ color: "red" }} className="text-center">
                {error}
            </div>
        );

    return (
        <div className="grid justify-content-center" data-cy="entityTable">
            {plans.map((plan) => {
                const title = <h4 className="text-center">{plan.name}</h4>;
                const subTitle = (
                    <p className="text-center font-bold">
                        {plan.price} {plan.currency}{" "}
                        <small className="text-base font-normal">/{plan.type.toLowerCase()}</small>
                    </p>
                );
                const footer = (
                    <div className="flex justify-content-center mt-1">
                        <Button label={buttonLabel} onClick={() => onPlanSelect(plan)} data-cy="selectPlanButton" />
                    </div>
                );

                return (
                    <div key={plan.code} className="col-12 md:col-6 lg:col-4">
                        <Card title={title} subTitle={subTitle} footer={footer} className="h-full">
                            <h4>What's included:</h4>
                            <ul>
                                {plan.features?.map((feature, index) => (
                                    <li key={index}>{feature}</li>
                                ))}
                            </ul>
                        </Card>
                    </div>
                );
            })}
        </div>
    );
};
