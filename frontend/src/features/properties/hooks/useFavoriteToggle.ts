import { useCallback, useState } from "react";
import { favoriteEndpoints } from "../../../services/endpoints";
import { useToast } from "../../../store/ToastContext";
import { errorMessage } from "../../../services/api/errors";

// optimistic: the heart flips immediately and rolls back if the request fails
export function useFavoriteToggle(propertyId: string, initial: boolean, onChange?: (isFavorite: boolean) => void) {
    const toast = useToast();
    const [isFavorite, setIsFavorite] = useState(initial);
    const [busy, setBusy] = useState(false);

    const toggle = useCallback(async () => {
        if (busy) return;
        const next = !isFavorite;
        setIsFavorite(next);
        setBusy(true);
        try {
            if (next) await favoriteEndpoints.add(propertyId);
            else await favoriteEndpoints.remove(propertyId);
            onChange?.(next);
        } catch (e) {
            setIsFavorite(!next);
            toast.error(errorMessage(e));
        } finally {
            setBusy(false);
        }
    }, [busy, isFavorite, propertyId, onChange, toast]);

    return { isFavorite, toggle, busy };
}
