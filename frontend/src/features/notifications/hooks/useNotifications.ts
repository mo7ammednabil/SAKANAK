import { useState } from "react";
import { NotificationFilter } from "../../../types";
import { useQuery } from "../../../hooks/useQuery";
import { notificationEndpoints } from "../../../services/endpoints";

export function useNotifications() {
    const [filter, setFilter] = useState<NotificationFilter>("all");
    const [page, setPage] = useState(1);
    const query = useQuery(async () => (await notificationEndpoints.list(filter, page, 15)).data, [filter, page]);
    const changeFilter = (next: NotificationFilter) => {
        setFilter(next);
        setPage(1);
    };
    return { ...query, filter, changeFilter, page, setPage };
}

// tells the header (useUnreadCount) to reload its badge
export const notifyBadgeChanged = () => window.dispatchEvent(new Event("sakanak:notifications-changed"));
