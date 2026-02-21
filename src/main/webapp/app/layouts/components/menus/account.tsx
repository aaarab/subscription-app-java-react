import React from "react";
import { useNavigate, useLocation } from "react-router-dom";
import { Button } from "primereact/button";
import { getLoginUrl } from "app/shared/util/url-utils";

export const AccountMenu = ({ isAuthenticated = false }) => {
    const navigate = useNavigate();
    const pageLocation = useLocation();

    const handleSignIn = () => {
        navigate(getLoginUrl(), {
            state: { from: pageLocation },
        });
    };

    const handleSignOut = () => {
        navigate("/logout");
    };

    return (
        <div className="flex align-items-center gap-2">
            {!isAuthenticated ? (
                <Button
                    label="Sign in"
                    icon="pi pi-sign-in"
                    className="p-button-text p-button-plain p-3 font-semibold"
                    onClick={handleSignIn}
                    data-cy="login"
                />
            ) : (
                <Button
                    label="Sign out"
                    icon="pi pi-sign-out"
                    className="p-button-text p-button-plain p-3 font-semibold hover:text-primary"
                    onClick={handleSignOut}
                    data-cy="logout"
                />
            )}
        </div>
    );
};

export default AccountMenu;
