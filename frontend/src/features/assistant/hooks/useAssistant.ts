import { useCallback, useRef, useState } from "react";
import { AssistantResponse, AssistantSearchInput } from "../../../types";
import { assistantEndpoints } from "../../../services/endpoints";
import { errorMessage } from "../../../services/api/errors";

export interface Turn {
    id: number;
    query: string;
    loading: boolean;
    response: AssistantResponse | null;
    error: string | null;
}

// the conversation lives only in the page (the first version does not save the history)
export function useAssistant() {
    const [turns, setTurns] = useState<Turn[]>([]);
    const counter = useRef(0);

    const ask = useCallback(async (input: AssistantSearchInput) => {
        const id = ++counter.current;
        setTurns((prev) => [...prev, { id, query: input.query, loading: true, response: null, error: null }]);
        try {
            const { data } = await assistantEndpoints.search(input);
            setTurns((prev) => prev.map((t) => (t.id === id ? { ...t, loading: false, response: data } : t)));
        } catch (e) {
            setTurns((prev) => prev.map((t) => (t.id === id ? { ...t, loading: false, error: errorMessage(e) } : t)));
        }
    }, []);

    const busy = turns.some((t) => t.loading);
    return { turns, ask, busy, clear: () => setTurns([]) };
}
