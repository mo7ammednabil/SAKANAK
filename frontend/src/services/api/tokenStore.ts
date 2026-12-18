import { SessionUser } from "../../types";

const ACCESS = "sk_access";
const REFRESH = "sk_refresh";
const USER = "sk_user";

// storage can throw (private mode / blocked), so every access is wrapped
const read = (key: string): string | null => {
    try {
        return localStorage.getItem(key);
    } catch {
        return null;
    }
};
const write = (key: string, value: string | null) => {
    try {
        if (value === null) localStorage.removeItem(key);
        else localStorage.setItem(key, value);
    } catch {
        /* ignore */
    }
};

export const tokenStore = {
    getAccess: () => read(ACCESS),
    getRefresh: () => read(REFRESH),
    setTokens(access: string, refresh: string) {
        write(ACCESS, access);
        write(REFRESH, refresh);
    },
    getUser(): SessionUser | null {
        const raw = read(USER);
        if (!raw) return null;
        try {
            return JSON.parse(raw) as SessionUser;
        } catch {
            return null;
        }
    },
    setUser: (user: SessionUser | null) => write(USER, user ? JSON.stringify(user) : null),
    clear() {
        write(ACCESS, null);
        write(REFRESH, null);
        write(USER, null);
    },
};

// reads the "exp" claim (seconds) of a JWT without verifying it, only to know when to refresh
export const tokenExpiresAt = (token: string): number | null => {
    try {
        const part = token.split(".")[1];
        if (!part) return null;
        const json = atob(part.replace(/-/g, "+").replace(/_/g, "/"));
        const exp = (JSON.parse(json) as { exp?: number }).exp;
        return typeof exp === "number" ? exp * 1000 : null;
    } catch {
        return null;
    }
};
