import { useCallback, useState } from "react";
import { useToast } from "../store/ToastContext";
import { errorMessage } from "../services/api/errors";

// wraps an action: loading flag + error toast. run() returns the result or null on failure
export function useMutation<A extends unknown[], R>(action: (...args: A) => Promise<R>, successMessage?: string) {
    const toast = useToast();
    const [loading, setLoading] = useState(false);

    const run = useCallback(
        async (...args: A): Promise<R | null> => {
            setLoading(true);
            try {
                const result = await action(...args);
                if (successMessage) toast.success(successMessage);
                return result;
            } catch (e) {
                toast.error(errorMessage(e));
                return null;
            } finally {
                setLoading(false);
            }
        },
        // eslint-disable-next-line react-hooks/exhaustive-deps
        [action, successMessage]
    );

    return { run, loading };
}
