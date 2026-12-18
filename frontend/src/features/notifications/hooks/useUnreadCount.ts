import { useEffect, useState } from "react";
import { notificationEndpoints } from "../../../services/endpoints";

const POLL_MS = 60_000;

// the backend has no websocket for notifications yet, so the header polls the cheap unread-count route
export function useUnreadCount(): number {
    const [count, setCount] = useState(0);

    useEffect(() => {
        let alive = true;
        const load = () =>
            notificationEndpoints
                .unreadCount()
                .then(({ data }) => alive && setCount(data.unreadCount))
                .catch(() => undefined);
        void load();
        const id = setInterval(load, POLL_MS);
        window.addEventListener("sakanak:notifications-changed", load);
        return () => {
            alive = false;
            clearInterval(id);
            window.removeEventListener("sakanak:notifications-changed", load);
        };
    }, []);

    return count;
}
