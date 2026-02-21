import React, { type ErrorInfo } from "react";
import { Card } from "primereact/card";
import { Message } from "primereact/message";

interface IErrorBoundaryProps {
    readonly children: React.ReactNode;
}

interface IErrorBoundaryState {
    readonly error: any;
    readonly errorInfo: ErrorInfo | null;
}

const isDevelopment = import.meta.env.VITE_DEV;

class ErrorBoundary extends React.Component<IErrorBoundaryProps, IErrorBoundaryState> {
    readonly state: IErrorBoundaryState = { error: undefined, errorInfo: null };

    componentDidCatch(error: any, errorInfo: ErrorInfo) {
        this.setState({
            error,
            errorInfo,
        });
    }

    render() {
        const { error, errorInfo } = this.state;

        if (errorInfo) {
            const errorDetails = isDevelopment ? (
                <div className="mt-4 p-3 surface-ground border-round overflow-auto text-xs font-monospace line-height-3">
                    <p className="font-bold text-red-500 m-0 mb-2">{error && error.toString()}</p>
                    <pre className="m-0 white-space-pre-wrap">{errorInfo.componentStack}</pre>
                </div>
            ) : null;

            return (
                <div className="flex justify-content-center align-items-center min-h-screen p-3 surface-100">
                    <Card
                        title="Oops! Something went wrong"
                        subTitle="An unexpected error has occurred in the application."
                        className="shadow-4 w-full md:w-8 lg:w-6"
                    >
                        <Message
                            severity="error"
                            text="The system encountered a critical error and cannot continue."
                            className="w-full justify-content-start"
                        />

                        {errorDetails}

                        <div className="mt-4 flex justify-content-end">
                            <button
                                className="p-button p-component p-button-secondary"
                                onClick={() => window.location.reload()}
                            >
                                <span className="p-button-icon p-button-icon-left pi pi-refresh"></span>
                                <span className="p-button-label">Reload Application</span>
                            </button>
                        </div>
                    </Card>
                </div>
            );
        }

        return this.props.children;
    }
}

export default ErrorBoundary;
