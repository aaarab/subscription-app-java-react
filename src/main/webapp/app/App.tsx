import { BrowserRouter, Routes, Route } from "react-router-dom";
import { Layout } from "app/layouts/layout-component";
import ErrorBoundary from "./layouts/error/error-boundary";
import AppRoutes from "./app-routes";
import { AuthProvider } from "./shared/auth/auth-context";
import { NotificationProvider } from "./shared/auth/notification-context";
import { ConfirmationProvider } from "./shared/auth/confirmation-context";
import "./App.css";
import AxiosInterceptorManager from "./shared/auth/axios-interceptor-manager";

function App() {
    return (
        <BrowserRouter>
            <AuthProvider>
                <AxiosInterceptorManager />
                <NotificationProvider>
                    <ConfirmationProvider>
                        <ErrorBoundary>
                            <Routes>
                                <Route element={<Layout />}>
                                    <Route path="*" element={<AppRoutes />} />
                                </Route>
                            </Routes>
                        </ErrorBoundary>
                    </ConfirmationProvider>
                </NotificationProvider>
            </AuthProvider>
        </BrowserRouter>
    );
}

export default App;
