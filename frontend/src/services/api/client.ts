import { ApiSuccess } from "../../types";
import { ApiError, isFailure } from "./errors";
import { tokenExpiresAt, tokenStore } from "./tokenStore";

export const API_URL: string = (import.meta.env.VITE_API_URL as string | undefined) ?? "http://localhost:7000";

// the backend only rotates when the access token has less than 5 minutes left, so we refresh at 4
const REFRESH_WINDOW_MS = 4 * 60 * 1000;

export const AUTH_LOGOUT_EVENT = "sakanak:logout";

type Query = Record<string, string | number | boolean | string[] | undefined | null>;

interface RequestOptions {
    method?: "GET" | "POST" | "PATCH" | "PUT" | "DELETE";
    query?: Query;
    body?: unknown;
    form?: FormData;
    auth?: boolean;
    signal?: AbortSignal;
}

const buildUrl = (path: string, query?: Query): string => {
    const url = new URL(API_URL + path);
    if (query) {
        for (const [key, value] of Object.entries(query)) {
            if (value === undefined || value === null || value === "") continue;
            if (Array.isArray(value)) {
                if (value.length) url.searchParams.set(key, value.join(","));
                continue;
            }
            url.searchParams.set(key, String(value));
        }
    }
    return url.toString();
};

// ---------- token refresh with a queue ----------
// every request that needs a refresh waits for the same single promise

let refreshing: Promise<string | null> | null = null;

const doRefresh = async (): Promise<string | null> => {
    const refresh = tokenStore.getRefresh();
    if (!refresh) return null;

    try {
        const response = await fetch(buildUrl("/user/rotate-token"), {
            method: "POST",
            headers: { Authorization: `Bearer ${refresh}` },
        });
        const body = await response.json().catch(() => null);

        // 409 = the current access token is still valid, nothing to rotate
        if (response.status === 409) return tokenStore.getAccess();

        if (!response.ok || !body?.data?.access_token) {
            tokenStore.clear();
            window.dispatchEvent(new Event(AUTH_LOGOUT_EVENT));
            return null;
        }

        tokenStore.setTokens(body.data.access_token as string, (body.data.refresh_token as string) ?? refresh);
        return body.data.access_token as string;
    } catch {
        // network problem: keep the session, the next request will try again
        return tokenStore.getAccess();
    }
};

export const refreshTokens = (): Promise<string | null> => {
    if (!refreshing) {
        refreshing = doRefresh().finally(() => {
            refreshing = null;
        });
    }
    return refreshing;
};

const getAccessToken = async (): Promise<string | null> => {
    const access = tokenStore.getAccess();
    if (!access) return null;
    const expiresAt = tokenExpiresAt(access);
    if (expiresAt !== null && expiresAt - Date.now() < REFRESH_WINDOW_MS) {
        return (await refreshTokens()) ?? null;
    }
    return access;
};

// ---------- the single fetch wrapper ----------

const send = async (path: string, options: RequestOptions, token: string | null): Promise<Response> => {
    const headers: Record<string, string> = {};
    if (token) headers.Authorization = `Bearer ${token}`;

    let body: BodyInit | undefined;
    if (options.form) {
        body = options.form; // the browser sets the multipart boundary
    } else if (options.body !== undefined) {
        headers["Content-Type"] = "application/json";
        body = JSON.stringify(options.body);
    }

    try {
        return await fetch(buildUrl(path, options.query), {
            method: options.method ?? "GET",
            headers,
            body,
            signal: options.signal ?? null,
        });
    } catch (error) {
        if ((error as Error).name === "AbortError") throw error;
        throw new ApiError(0, "Cannot reach the server, check your connection");
    }
};

const withAuth = async (path: string, options: RequestOptions): Promise<Response> => {
    const wantsAuth = options.auth !== false;
    let response = await send(path, options, wantsAuth ? await getAccessToken() : null);

    if (response.status === 401 && wantsAuth && tokenStore.getRefresh()) {
        const fresh = await refreshTokens();
        if (fresh) response = await send(path, options, fresh);
    }
    return response;
};

const toError = async (response: Response): Promise<ApiError> => {
    const body: unknown = await response.json().catch(() => null);
    if (isFailure(body)) return new ApiError(body.status, body.err_message, body.cause);
    return new ApiError(response.status, response.statusText || "Request failed");
};

export async function request<T>(path: string, options: RequestOptions = {}): Promise<ApiSuccess<T>> {
    const response = await withAuth(path, options);
    if (!response.ok) {
        const error = await toError(response);
        if (response.status === 401 && options.auth !== false) {
            tokenStore.clear();
            window.dispatchEvent(new Event(AUTH_LOGOUT_EVENT));
        }
        throw error;
    }
    return (await response.json()) as ApiSuccess<T>;
}

// binary / text responses (images, csv) still need the bearer token
export async function requestBlob(path: string, signal?: AbortSignal): Promise<{ blob: Blob; fileName: string | null }> {
    const response = await withAuth(path, signal ? { signal } : {});
    if (!response.ok) throw await toError(response);
    const disposition = response.headers.get("Content-Disposition");
    const fileName = disposition?.match(/filename="?([^";]+)"?/)?.[1] ?? null;
    return { blob: await response.blob(), fileName };
}

export const api = {
    get: <T>(path: string, query?: Query, signal?: AbortSignal) =>
        request<T>(path, { query, ...(signal ? { signal } : {}) } as RequestOptions),
    post: <T>(path: string, body?: unknown, auth = true) => request<T>(path, { method: "POST", body, auth }),
    patch: <T>(path: string, body?: unknown) => request<T>(path, { method: "PATCH", body }),
    delete: <T>(path: string, body?: unknown) => request<T>(path, { method: "DELETE", body }),
    upload: <T>(path: string, form: FormData, method: "POST" | "PATCH" = "POST") => request<T>(path, { method, form }),
};
