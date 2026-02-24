import React from "react";
import ErrorBoundaryRoutes from "app/layouts/error/error-boundary-routes";
import { Route } from "react-router-dom";
import SubscriptionList from "./subscription/list/subscription-list";
import PageNotFound from "app/layouts/error/page-not-found";

export default () => {
    return (
        <div>
            <ErrorBoundaryRoutes>
                <Route path="subscription" element={<SubscriptionList />} />
                <Route path="*" element={<PageNotFound />} />
            </ErrorBoundaryRoutes>
        </div>
    );
};
