import { ReactNode } from "react";
import { BrowserRouter } from "react-router-dom";
import { AuthProvider } from "../store/AuthContext";
import { LangProvider } from "../store/LangContext";
import { ToastProvider } from "../store/ToastContext";

// the order matters: the toast and the language are used by the auth screens
export function Providers({ children }: { children: ReactNode }) {
    return (
        <BrowserRouter>
            <LangProvider>
                <ToastProvider>
                    <AuthProvider>{children}</AuthProvider>
                </ToastProvider>
            </LangProvider>
        </BrowserRouter>
    );
}
