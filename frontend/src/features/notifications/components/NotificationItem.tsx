import { Bell, Building2, ClipboardList, MessageSquare, Users } from "lucide-react";
import { AppNotification, NotificationType } from "../../../types";
import { timeAgo } from "../../../utils/format";

const ICON: Record<NotificationType, typeof Bell> = { booking: ClipboardList, roommate: Users, message: MessageSquare, property: Building2, system: Bell };

export function NotificationItem({ item, onOpen }: { item: AppNotification; onOpen: (item: AppNotification) => void }) {
    const Icon = ICON[item.type] ?? Bell;
    return (
        <button onClick={() => onOpen(item)} className={`card w-full text-start flex gap-3 ${item.isRead ? "" : "bg-lb"}`}>
            <Icon size={18} className="mt-1 shrink-0" />
            <div className="flex-1 min-w-0">
                <div className={item.isRead ? "" : "font-semibold"}>{item.title}</div>
                <div className="text-sm text-slate-600">{item.body}</div>
                <div className="text-xs text-slate-500 mt-1">{timeAgo(item.createdAt)}</div>
            </div>
            {!item.isRead && <span className="w-2 h-2 rounded-full bg-teal mt-2" />}
        </button>
    );
}
