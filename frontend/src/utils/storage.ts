// small safe wrapper for non-critical per-browser values (language, mock data)
export const getItem = (key: string): string | null => {
    try {
        return localStorage.getItem(key);
    } catch {
        return null;
    }
};

export const setItem = (key: string, value: string): void => {
    try {
        localStorage.setItem(key, value);
    } catch {
        /* ignore */
    }
};

export const readJson = <T>(key: string, fallback: T): T => {
    const raw = getItem(key);
    if (!raw) return fallback;
    try {
        return JSON.parse(raw) as T;
    } catch {
        return fallback;
    }
};

export const writeJson = (key: string, value: unknown): void => setItem(key, JSON.stringify(value));
