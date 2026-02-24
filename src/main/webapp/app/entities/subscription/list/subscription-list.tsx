import React, { useState, useEffect, useCallback } from "react";
import { DataTable, type DataTableStateEvent } from "primereact/datatable";
import { Column } from "primereact/column";
import { Button } from "primereact/button";
import { Tag } from "primereact/tag";
import { SubscriptionService } from "../service/subscription.service";
import { type ISubscription } from "../subscription.model";
import { useNotification } from "app/shared/auth/notification-context";
import { useConfirmation } from "app/shared/auth/confirmation-context";
import { ITEMS_PER_PAGE } from "app/config/constants";
import { SubscriptionStatus } from "app/entities/enumerations/subscription-status.enum";
import { Dialog } from "primereact/dialog";
import SubscriptionUpdate from "../update/subscription-update";
import { PlanList } from "app/entities/plan/list/plan-list";
import type { IPlan } from "app/entities/plan/plan.model";

const subscriptionService = new SubscriptionService();

export const SubscriptionList = () => {
    const [subscriptions, setSubscriptions] = useState<ISubscription[]>([]);
    const [loading, setLoading] = useState(false);
    const [totalRecords, setTotalRecords] = useState(0);
    const [lazyParams, setLazyParams] = useState<DataTableStateEvent>({
        first: 0,
        rows: ITEMS_PER_PAGE,
        page: 0,
        sortField: "id",
        sortOrder: -1,
        filters: {},
        multiSortMeta: [],
    });

    const { showSuccess, showError } = useNotification();
    const { confirm } = useConfirmation();
    const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
    const [isChangePlanModalOpen, setIsChangePlanModalOpen] = useState(false);

    const handleCreateSuccess = () => {
        setIsCreateModalOpen(false);
        loadSubscriptions();
    };

    const loadSubscriptions = useCallback(async () => {
        setLoading(true);
        try {
            const page = lazyParams.page || 0;
            const size = lazyParams.rows;
            const sortField = lazyParams.sortField || "id";
            const sortOrder = lazyParams.sortOrder === 1 ? "asc" : "desc";
            const sort = `${sortField},${sortOrder}`;

            const { data, total } = await subscriptionService.query({
                page,
                size,
                sort,
            });

            setSubscriptions(data);
            setTotalRecords(total);
        } catch (error) {
            showError("Failed to fetch subscriptions");
        } finally {
            setLoading(false);
        }
    }, [lazyParams, showError]);

    useEffect(() => {
        loadSubscriptions();
    }, [loadSubscriptions]);

    const onPage = (event: DataTableStateEvent) => {
        setLazyParams(event);
    };

    const onSort = (event: DataTableStateEvent) => {
        setLazyParams(event);
    };

    const statusBodyTemplate = (rowData: ISubscription) => {
        const getSeverity = (status: SubscriptionStatus) => {
            switch (status) {
                case SubscriptionStatus.ACTIVE:
                    return "success";
                case SubscriptionStatus.CANCELED:
                    return "danger";
                case SubscriptionStatus.PENDING:
                    return "warning";
                case SubscriptionStatus.EXPIRED:
                    return "info";
                default:
                    return null;
            }
        };

        return <Tag value={rowData.status} severity={getSeverity(rowData.status as SubscriptionStatus)} />;
    };

    const dateBodyTemplate = (rowData: ISubscription, field: keyof ISubscription) => {
        if (!rowData[field]) return "-";
        return new Date(rowData[field] as string).toLocaleDateString();
    };

    const cancelSubscription = (_rowData: ISubscription) => {
        confirm({
            message: "Are you sure you want to cancel this subscription?",
            header: "Confirm Cancellation",
            icon: "pi pi-exclamation-triangle",
            accept: async () => {
                try {
                    await subscriptionService.cancel();
                    showSuccess("Subscription canceled successfully");
                    loadSubscriptions();
                } catch (e) {
                    showError("Failed to cancel subscription");
                }
            },
        });
    };

    const actionBodyTemplate = (rowData: ISubscription) => {
        if (rowData.status === SubscriptionStatus.ACTIVE) {
            return (
                <Button
                    icon="pi pi-times"
                    rounded
                    text
                    severity="danger"
                    aria-label="Cancel"
                    onClick={() => cancelSubscription(rowData)}
                    tooltip="Cancel Subscription"
                    data-cy="cancelSubscriptionButton"
                />
            );
        }
        return null;
    };

    const handleChangePlan = async (plan: IPlan) => {
        try {
            await subscriptionService.changePlan(plan.code);
            showSuccess("Plan changed successfully");
            setIsChangePlanModalOpen(false);
            loadSubscriptions();
        } catch (e) {
            showError("Failed to change plan");
        }
    };

    return (
        <div className="grid">
            <div className="col-12">
                <div className="card">
                    <div className="flex justify-content-between align-items-center mb-4">
                        <h5 data-cy="subscriptionsHeading" className="m-0">
                            Subscriptions
                        </h5>
                        <div>
                            <Button
                                severity="danger"
                                icon="pi pi-refresh"
                                label="Change Plan"
                                onClick={() => setIsChangePlanModalOpen(true)}
                                className="mr-2"
                                data-cy="changePlan"
                            />
                            <Button
                                icon="pi pi-plus"
                                label="Create new subscription"
                                onClick={() => setIsCreateModalOpen(true)}
                                data-cy="creatEntity"
                            />
                        </div>
                    </div>
                    <DataTable
                        value={subscriptions}
                        lazy
                        paginator
                        first={lazyParams.first}
                        rows={lazyParams.rows}
                        totalRecords={totalRecords}
                        onPage={onPage}
                        onSort={onSort}
                        sortField={lazyParams.sortField}
                        sortOrder={lazyParams.sortOrder}
                        loading={loading}
                        tableStyle={{ minWidth: "50rem" }}
                        rowsPerPageOptions={[5, 10, 20]}
                        data-cy="entityTable"
                    >
                        <Column field="id" header="ID" sortable style={{ width: "10%" }} />
                        <Column field="planName" header="Plan" sortable style={{ width: "20%" }} />
                        <Column
                            field="startDate"
                            header="Start Date"
                            body={(r) => dateBodyTemplate(r, "startDate")}
                            sortable
                            style={{ width: "20%" }}
                        />
                        <Column
                            field="endDate"
                            header="End Date"
                            body={(r) => dateBodyTemplate(r, "endDate")}
                            sortable
                            style={{ width: "20%" }}
                        />
                        <Column
                            field="status"
                            header="Status"
                            body={statusBodyTemplate}
                            sortable
                            style={{ width: "15%" }}
                        />
                        <Column body={actionBodyTemplate} exportable={false} style={{ width: "15%" }} />
                    </DataTable>
                </div>
            </div>
            <Dialog
                header="Create Subscription"
                visible={isCreateModalOpen}
                style={{ width: "50vw" }}
                onHide={() => setIsCreateModalOpen(false)}
            >
                <SubscriptionUpdate onSuccess={handleCreateSuccess} onCancel={() => setIsCreateModalOpen(false)} />
            </Dialog>
            <Dialog
                header="Change Plan"
                visible={isChangePlanModalOpen}
                style={{ width: "90vw" }}
                onHide={() => setIsChangePlanModalOpen(false)}
            >
                <PlanList onPlanSelect={handleChangePlan} buttonLabel="Select Plan" />
            </Dialog>
        </div>
    );
};

export default SubscriptionList;
