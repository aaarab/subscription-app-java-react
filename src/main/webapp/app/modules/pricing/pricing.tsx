import React from "react";
import type { IPlan } from "app/entities/plan/plan.model";
import { PlanList } from "app/entities/plan/list/plan-list";
import { createSearchParams, useNavigate } from "react-router-dom";

export const Pricing = () => {
    const navigate = useNavigate();

    const handlePlanSelection = (plan: IPlan) => {
        navigate({
            pathname: "/register",
            search: createSearchParams({
                code: plan.code,
            }).toString(),
        });
    };

    return (
        <div className="p-3">
            <div className="text-center mb-4">
                <h1>Pricing</h1>
                <p>You can cancel or change your plan any time.</p>
            </div>
            <PlanList onPlanSelect={handlePlanSelection} />
        </div>
    );
};

export default Pricing;
