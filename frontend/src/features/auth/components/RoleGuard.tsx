import { ReactNode } from "react";
import { Navigate, useLocation } from "react-router-dom";
import { Role } from "../../../types";
import { useAuth } from "../../../store/AuthContext";

// not logged in -> /login, wrong role -> the home of the user's own role
export function RoleGuard({ role, children }: { role: Role; children: ReactNode }) {
    const { user } = useAuth();
    const location = useLocation();
    if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />;
    if (user.role !== role) return <Navigate to={`/${user.role}`} replace />;
    return <>{children}</>;
}

// login / signup pages are not for logged-in users
export function GuestOnly({ children }: { children: ReactNode }) {
    const { user } = useAuth();
    if (user) return <Navigate to={`/${user.role}`} replace />;
    return <>{children}</>;
}
