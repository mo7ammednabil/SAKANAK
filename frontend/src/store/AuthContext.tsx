import { createContext, ReactNode, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { Role, SessionUser } from "../types";
import { authEndpoints, userEndpoints, LOGOUT_ONE } from "../services/endpoints";
import { AUTH_LOGOUT_EVENT } from "../services/api/client";
import { tokenStore } from "../services/api/tokenStore";

interface AuthValue {
    user: SessionUser | null;
    login: (identifier: string, password: string) => Promise<SessionUser>;
    logout: () => Promise<void>;
    switchRole: () => Promise<Role>;
    patchUser: (patch: Partial<SessionUser>) => void;
}

const AuthCtx = createContext<AuthValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
    const [user, setUser] = useState<SessionUser | null>(() => (tokenStore.getAccess() ? tokenStore.getUser() : null));

    // the api client fires this event when the refresh token is rejected
    useEffect(() => {
        const onLogout = () => setUser(null);
        window.addEventListener(AUTH_LOGOUT_EVENT, onLogout);
        return () => window.removeEventListener(AUTH_LOGOUT_EVENT, onLogout);
    }, []);

    const login = useCallback(async (identifier: string, password: string) => {
        const { data } = await authEndpoints.login(identifier, password);
        tokenStore.setTokens(data.access_token, data.refresh_token);
        tokenStore.setUser(data.user);
        setUser(data.user);
        return data.user;
    }, []);

    const logout = useCallback(async () => {
        try {
            await userEndpoints.logout(LOGOUT_ONE);
        } catch {
            /* the local session is cleared anyway */
        }
        tokenStore.clear();
        setUser(null);
    }, []);

    const patchUser = useCallback((patch: Partial<SessionUser>) => {
        setUser((prev) => {
            if (!prev) return prev;
            const next = { ...prev, ...patch };
            tokenStore.setUser(next);
            return next;
        });
    }, []);

    const switchRole = useCallback(async (): Promise<Role> => {
        if (!user || user.role === "admin") throw new Error("This account cannot switch roles");
        const target = user.role === "student" ? "owner" : "student";
        const { data } = await userEndpoints.switchRole(target);
        patchUser({ role: data.role });
        return data.role;
    }, [user, patchUser]);

    const value = useMemo(() => ({ user, login, logout, switchRole, patchUser }), [user, login, logout, switchRole, patchUser]);
    return <AuthCtx.Provider value={value}>{children}</AuthCtx.Provider>;
}

export const useAuth = (): AuthValue => {
    const ctx = useContext(AuthCtx);
    if (!ctx) throw new Error("useAuth must be used inside AuthProvider");
    return ctx;
};

// the pages under the guards always have a user
export const useUser = (): SessionUser => {
    const { user } = useAuth();
    if (!user) throw new Error("useUser needs a logged in user");
    return user;
};
