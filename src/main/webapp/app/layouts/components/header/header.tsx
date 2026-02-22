import React from "react";
import { Menubar } from "primereact/menubar";
import { ProgressBar } from "primereact/progressbar"; // Alternative to LoadingBar
import { Brand } from "./header-components";
import { AccountMenu, EntitiesMenu } from "../menus";
import { Link, useLocation } from "react-router-dom";
import type { MenuItem, MenuItemOptions } from "primereact/menuitem";
import { classNames } from "primereact/utils";

export interface IHeaderProps {
    isAuthenticated: boolean;
    isAdmin: boolean;
}

const Header = (props: IHeaderProps) => {
    const location = useLocation();
    const isPricingActive = location.pathname === "/pricing";

    const start = <Brand />;

    // We wrap our menu components to fit into the PrimeReact 'end' slot
    // or handle them as menu items.
    const end = (
        <div className="flex align-items-center gap-2">
            <AccountMenu isAuthenticated={props.isAuthenticated} />
        </div>
    );

    const menuModel = [
        !props.isAuthenticated && {
            label: "Pricing",
            icon: "pi pi-tag",
            template: (item: MenuItem, options: MenuItemOptions) => {
                return (
                    <Link
                        to="/pricing"
                        className={classNames(options.className, { "p-highlight": isPricingActive })}
                        onClick={options.onClick}
                        data-cy="pricing-nav-link"
                    >
                        <span className={`${options.iconClassName} mr-2`}></span>
                        <span className={options.labelClassName}>{item.label}</span>
                    </Link>
                );
            },
        },
        !props.isAuthenticated && {
            label: "Register",
            icon: "pi pi-user-plus",
            template: (item: MenuItem, options: MenuItemOptions) => {
                return (
                    <Link
                        to="/register"
                        className={options.className}
                        onClick={options.onClick}
                        data-cy="register-nav-link"
                    >
                        <span className={`${options.iconClassName} mr-2`}></span>
                        <span className={options.labelClassName}>{item.label}</span>
                    </Link>
                );
            },
        },
        props.isAuthenticated && {
            template: <EntitiesMenu />,
        },
    ].filter(Boolean) as any;

    return (
        <div id="app-header">
            <ProgressBar mode="indeterminate" style={{ height: "3px", display: "none" }} className="loading-bar" />

            <div className="card">
                <Menubar start={start} end={end} model={menuModel} />
            </div>
        </div>
    );
};

export default Header;
