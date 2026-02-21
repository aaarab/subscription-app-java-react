import React, { useRef } from "react";
import { Menu } from "primereact/menu";
import { useNavigate } from "react-router-dom";
import EntitiesMenuItems from "app/entities/menu";

export const EntitiesMenu: React.FC = () => {
    const menu = useRef<Menu>(null);
    const navigate = useNavigate();

    const items = EntitiesMenuItems.map((item) => ({
        ...item,
        command: () => {
            if (item.url) navigate(item.url);
        },
    }));

    return (
        <div className="flex align-items-center">
            <Menu model={items} popup ref={menu} id="entity-menu" style={{ width: "200px" }} />
        </div>
    );
};

export default EntitiesMenu;
