import React from "react";
import { Message } from "primereact/message";

const PageNotFound = () => {
    return (
        <div className="flex flex-column align-items-center justify-content-center min-h-screen p-3">
            <div className="surface-card p-5 shadow-2 border-round w-full lg:w-6">
                <div className="text-center mb-5">
                    <i className="pi pi-exclamation-circle text-red-500 text-5xl mb-3"></i>
                    <h1 className="text-900 font-bold text-4xl mb-2">404</h1>
                    <span className="text-600 font-medium">Page Not Found</span>
                </div>

                <Message
                    severity="error"
                    text="The page you are looking for does not exist."
                    className="w-full justify-content-start"
                />

                <div className="mt-5 text-center">
                    <a href="/" className="p-button p-component p-button-text">
                        <span className="pi pi-home mr-2"></span>
                        <span className="p-button-label">Back to Home</span>
                    </a>
                </div>
            </div>
        </div>
    );
};

export default PageNotFound;
