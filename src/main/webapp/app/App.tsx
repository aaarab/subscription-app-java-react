import { BrowserRouter, Routes, Route } from "react-router-dom";
import { Layout } from "app/layouts/layout-component";
import ErrorBoundary from "./layouts/error/error-boundary";
import AppRoutes from "./app-routes";
import { AuthProvider } from "./shared/auth/auth-context";
import { NotificationProvider } from "./shared/auth/notification-context";
import { ConfirmationProvider } from "./shared/auth/confirmation-context";
import "./App.css";

function App() {
    return (
        <AuthProvider>
            <NotificationProvider>
                <ConfirmationProvider>
                    <BrowserRouter>
                        <ErrorBoundary>
                            <Routes>
                                <Route element={<Layout />}>
                                    <Route path="*" element={<AppRoutes />} />
                                </Route>
                            </Routes>
                        </ErrorBoundary>
                    </BrowserRouter>
                </ConfirmationProvider>
            </NotificationProvider>
        </AuthProvider>
    );
}

export default App;
