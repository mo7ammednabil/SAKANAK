import { api } from "../api/client";
import { AppNotification, NotificationFilter, Paginated } from "../../types";

export const notificationEndpoints = {
    list: (filter: NotificationFilter = "all", page = 1, limit = 20) =>
        api.get<Paginated<AppNotification> & { unreadCount: number }>("/notification", { filter, page, limit }),
    unreadCount: () => api.get<{ unreadCount: number }>("/notification/unread-count"),
    readAll: () => api.patch<{ updated: number }>("/notification/read-all"),
    read: (id: string) => api.patch<AppNotification>(`/notification/${id}/read`),
};
