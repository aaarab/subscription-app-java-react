import React from "react";
import "./footer.scss";

const Footer: React.FC = () => {
    return (
        <footer className="footer mt-auto py-4 bg-faded">
            <div className="grid grid-nogutter justify-content-center border-top-1 border-300">
                <div className="col-12 md:col-6 text-center py-3">
                    <p className="m-0 text-color-secondary font-medium">&copy; 2026 Carrefour. All rights reserved.</p>
                </div>
            </div>
        </footer>
    );
};

export default Footer;
