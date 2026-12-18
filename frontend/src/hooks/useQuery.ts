import { DependencyList, useCallback, useEffect, useRef, useState } from "react";
import { errorMessage } from "../services/api/errors";

interface QueryState<T> {
    data: T | null;
    loading: boolean;
    error: string | null;
    reload: () => Promise<void>;
    setData: (value: T | null | ((prev: T | null) => T | null)) => void;
}

// runs an async loader whenever deps change. A late response of an old request is ignored.
export function useQuery<T>(loader: (signal: AbortSignal) => Promise<T>, deps: DependencyList, enabled = true): QueryState<T> {
    const [data, setData] = useState<T | null>(null);
    const [loading, setLoading] = useState(enabled);
    const [error, setError] = useState<string | null>(null);
    const counter = useRef(0);
    const loaderRef = useRef(loader);
    loaderRef.current = loader;

    const run = useCallback(async () => {
        const id = ++counter.current;
        const controller = new AbortController();
        setLoading(true);
        setError(null);
        try {
            const result = await loaderRef.current(controller.signal);
            if (id === counter.current) setData(result);
        } catch (e) {
            if ((e as Error).name === "AbortError") return;
            if (id === counter.current) setError(errorMessage(e));
        } finally {
            if (id === counter.current) setLoading(false);
        }
    }, []);

    useEffect(() => {
        if (!enabled) {
            setLoading(false);
            return;
        }
        void run();
        return () => {
            counter.current++; // invalidate the in-flight request
        };
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [enabled, ...deps]);

    return { data, loading, error, reload: run, setData };
}
