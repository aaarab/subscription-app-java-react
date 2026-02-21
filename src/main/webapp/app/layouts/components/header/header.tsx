import React from "react";
import { Menubar } from "primereact/menubar";
import { ProgressBar } from "primereact/progressbar"; // Alternative to LoadingBar
import { Brand } from "./header-components";
import { AccountMenu, EntitiesMenu } from "../menus";

export interface IHeaderProps {
    isAuthenticated: boolean;
    isAdmin: boolean;
}

const Header = (props: IHeaderProps) => {
    const start = <Brand />;

    // We wrap our menu components to fit into the PrimeReact 'end' slot
    // or handle them as menu items.
    const end = (
        <div className="flex align-items-center gap-2">
            <AccountMenu isAuthenticated={props.isAuthenticated} />
        </div>
    );

    return (
        <div id="app-header">
            <ProgressBar mode="indeterminate" style={{ height: "3px", display: "none" }} className="loading-bar" />

            <div className="card">
                <Menubar
                    start={start}
                    end={end}
                    model={[props.isAuthenticated && { template: <EntitiesMenu /> }].filter(Boolean) as any}
                />
            </div>
        </div>
    );
};

export default Header;
