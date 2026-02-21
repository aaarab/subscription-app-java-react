import React, { createContext, useContext, type ReactNode } from "react";
import { ConfirmDialog, confirmDialog, type ConfirmDialogProps } from "primereact/confirmdialog";

interface ConfirmationContextType {
    confirm: (props: ConfirmDialogProps) => void;
}

const ConfirmationContext = createContext<ConfirmationContextType | undefined>(undefined);

export const ConfirmationProvider = ({ children }: { children: ReactNode }) => {
    const confirm = (props: ConfirmDialogProps) => {
        confirmDialog(props);
    };

    return (
        <ConfirmationContext.Provider value={{ confirm }}>
            <ConfirmDialog style={{ width: "30vw" }} />
            {children}
        </ConfirmationContext.Provider>
    );
};

export const useConfirmation = () => {
    const context = useContext(ConfirmationContext);
    if (context === undefined) {
        throw new Error("useConfirmation must be used within a ConfirmationProvider");
    }
    return context;
};
