import { EmptyState, ErrorState, Pagination, Spinner, Tabs } from "../../../components/ui";
import { PageHeader } from "../../../components/shared/PageHeader";
import { BookingFilter } from "../../../types";
import { useMyBookings } from "../hooks/useMyBookings";
import { BookingCard } from "./BookingCard";

type Tab = BookingFilter | "all";

export function MyBookingsView() {
    const { data, loading, error, reload, status, changeStatus, setPage } = useMyBookings();
    const c = data?.counts;
    return (
        <div className="space-y-4">
            <PageHeader title="My Bookings" />
            <Tabs<Tab>
                value={status ?? "all"}
                onChange={(key) => changeStatus(key === "all" ? undefined : key)}
                tabs={[
                    { key: "all", label: "All", count: c?.all },
                    { key: "pending", label: "Pending", count: c?.pending },
                    { key: "approved", label: "Approved", count: c?.approved },
                    { key: "rejected", label: "Rejected", count: c?.rejected },
                    { key: "cancelled", label: "Cancelled", count: c?.cancelled },
                ]}
            />
            {loading && !data && <Spinner />}
            {error && <ErrorState message={error} onRetry={reload} />}
            {data && !data.data.length && <EmptyState text="No bookings yet." />}
            <div className="grid md:grid-cols-2 gap-4">
                {data?.data.map((b) => <BookingCard key={b._id} booking={b} onChanged={reload} />)}
            </div>
            <Pagination info={data?.dataInfo} onPage={setPage} />
        </div>
    );
}
