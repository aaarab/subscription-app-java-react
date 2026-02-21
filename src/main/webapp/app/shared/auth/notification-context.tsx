import React, { createContext, useContext, useRef, useCallback, type ReactNode } from "react";
import { Toast } from "primereact/toast";

interface NotificationContextType {
    showSuccess: (message: string) => void;
    showError: (message: string) => void;
    showInfo: (message: string) => void;
    showWarn: (message: string) => void;
}

const NotificationContext = createContext<NotificationContextType | undefined>(undefined);

export const NotificationProvider = ({ children }: { children: ReactNode }) => {
    const toast = useRef<Toast>(null);

    const showSuccess = useCallback((message: string) => {
        toast.current?.show({ severity: "success", summary: "Success", detail: message, life: 3000 });
    }, []);

    const showError = useCallback((message: string) => {
        toast.current?.show({ severity: "error", summary: "Error", detail: message, life: 3000 });
    }, []);

    const showInfo = useCallback((message: string) => {
        toast.current?.show({ severity: "info", summary: "Info", detail: message, life: 3000 });
    }, []);

    const showWarn = useCallback((message: string) => {
        toast.current?.show({ severity: "warn", summary: "Warning", detail: message, life: 3000 });
    }, []);

    return (
        <NotificationContext.Provider value={{ showSuccess, showError, showInfo, showWarn }}>
            <Toast ref={toast} />
            {children}
        </NotificationContext.Provider>
    );
};

export const useNotification = () => {
    const context = useContext(NotificationContext);
    if (context === undefined) {
        throw new Error("useNotification must be used within a NotificationProvider");
    }
    return context;
};
