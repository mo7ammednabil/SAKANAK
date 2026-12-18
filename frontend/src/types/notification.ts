import { NotificationType } from "./enums";

export interface AppNotification {
    _id: string;
    type: NotificationType;
    title: string;
    body: string;
    isRead: boolean;
    data?: Record<string, string>;
    createdAt: string;
}
