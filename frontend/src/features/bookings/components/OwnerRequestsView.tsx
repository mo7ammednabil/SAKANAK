import { EmptyState, ErrorState, Pagination, Spinner, Tabs } from "../../../components/ui";
import { PageHeader } from "../../../components/shared/PageHeader";
import { useOwnerRequests } from "../hooks/useOwnerRequests";
import { RequestCard } from "./RequestCard";
import { useT } from "../../../store/LangContext";

export function OwnerRequestsView() {
    const { t } = useT();
    const { data, loading, error, reload, tab, changeTab, setPage } = useOwnerRequests();
    const c = data?.counts;
    return (
        <div className="space-y-4">
            <PageHeader title={t("Requests")} />
            <Tabs
                value={tab}
                onChange={changeTab}
                tabs={[
                    { key: "pending", label: t("Pending"), count: c?.pending },
                    { key: "approved", label: t("Approved"), count: c?.approved },
                    { key: "rejected", label: t("Rejected"), count: c?.rejected },
                ]}
            />
            {loading && !data && <Spinner />}
            {error && <ErrorState message={error} onRetry={reload} />}
            {data && !data.data.length && <EmptyState text="Nothing here." />}
            <div className="grid md:grid-cols-2 gap-4">
                {data?.data.map((r) => <RequestCard key={r._id} request={r} onChanged={reload} />)}
            </div>
            <Pagination info={data?.dataInfo} onPage={setPage} />
        </div>
    );
}
