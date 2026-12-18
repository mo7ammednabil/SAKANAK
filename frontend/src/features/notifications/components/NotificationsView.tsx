import { useNavigate } from "react-router-dom";
import { Button, EmptyState, ErrorState, Pagination, Spinner, Tabs } from "../../../components/ui";
import { PageHeader } from "../../../components/shared/PageHeader";
import { AppNotification } from "../../../types";
import { notificationEndpoints } from "../../../services/endpoints";
import { useMutation } from "../../../hooks/useMutation";
import { useUser } from "../../../store/AuthContext";
import { useT } from "../../../store/LangContext";
import { notifyBadgeChanged, useNotifications } from "../hooks/useNotifications";
import { NotificationItem } from "./NotificationItem";

export function NotificationsView() {
    const { t } = useT();
    const user = useUser();
    const navigate = useNavigate();
    const { data, loading, error, reload, filter, changeFilter, setPage } = useNotifications();
    const readAll = useMutation(notificationEndpoints.readAll);

    const markAll = async () => {
        if (await readAll.run()) {
            notifyBadgeChanged();
            void reload();
        }
    };

    // opening a notification marks it as read and goes to the related screen
    const open = async (item: AppNotification) => {
        if (!item.isRead) {
            await notificationEndpoints.read(item._id).catch(() => undefined);
            notifyBadgeChanged();
        }
        if (item.type === "booking") navigate(user.role === "owner" ? "/owner/requests" : user.role === "student" ? "/student/bookings" : "/");
        else if (item.type === "roommate") navigate(user.role === "student" ? "/student/community" : "/");
        else void reload();
    };

    return (
        <div className="space-y-4">
            <PageHeader title={t("Notifications")} action={<Button variant="secondary" className="py-2" loading={readAll.loading} onClick={markAll}>{t("Mark all read")}</Button>} />
            <Tabs
                value={filter}
                onChange={changeFilter}
                tabs={[
                    { key: "all", label: "All" },
                    { key: "unread", label: "Unread", count: data?.unreadCount },
                    { key: "booking", label: "Bookings" },
                    { key: "roommate", label: "Roommates" },
                ]}
            />
            {loading && !data && <Spinner />}
            {error && <ErrorState message={error} onRetry={reload} />}
            {data && !data.data.length && <EmptyState text="You're all caught up." />}
            <div className="space-y-2">{data?.data.map((n) => <NotificationItem key={n._id} item={n} onOpen={open} />)}</div>
            <Pagination info={data?.dataInfo} onPage={setPage} />
        </div>
    );
}
