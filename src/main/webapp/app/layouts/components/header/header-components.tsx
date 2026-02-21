import React from "react";
import { Link } from "react-router-dom";
import logo from "app/assets/carrefour.png";

export const BrandIcon = () => (
    <div className="brand-icon mr-2">
        <img src={logo} alt="Logo" style={{ height: "45px" }} />
    </div>
);

export const Brand = () => (
    <Link to="/" className="flex align-items-center no-underline text-900 mr-4">
        <BrandIcon />
        <span className="font-bold text-xl">Carreffour</span>
    </Link>
);
