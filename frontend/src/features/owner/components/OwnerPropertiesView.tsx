import { Link } from "react-router-dom";
import { EmptyState, ErrorState, Pagination, Spinner, Tabs } from "../../../components/ui";
import { PageHeader } from "../../../components/shared/PageHeader";
import { StatCard } from "../../../components/shared/StatCard";
import { useOwnerProperties } from "../hooks/useOwnerProperties";
import { OwnerPropertyCard } from "./OwnerPropertyCard";
import { money } from "../../../utils/format";
import { useT } from "../../../store/LangContext";

export function OwnerPropertiesView() {
    const { t } = useT();
    const { data, loading, error, reload, tab, changeTab, setPage } = useOwnerProperties();
    const c = data?.counts;

    return (
        <div className="space-y-4">
            <PageHeader title={t("Properties")} action={<Link to="/owner/properties/new" className="btn">+ {t("Add Property")}</Link>} />
            {data && (
                <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
                    <StatCard value={data.summary.totalListings} label="Listings" />
                    <StatCard value={data.summary.bedsTotal} label="Beds" />
                    <StatCard value={data.summary.bedsAvailable} label="Available beds" />
                    <StatCard value={money(data.summary.estMonthlyRevenue)} label="Est. monthly revenue" />
                </div>
            )}
            <Tabs
                value={tab}
                onChange={changeTab}
                tabs={[
                    { key: "all", label: "All", count: c?.all },
                    { key: "active", label: "Active", count: c?.active },
                    { key: "underReview", label: "Under review", count: c?.underReview },
                    { key: "draft", label: "Drafts", count: c?.draft },
                    { key: "rejected", label: "Rejected", count: c?.rejected },
                ]}
            />
            {loading && !data && <Spinner />}
            {error && <ErrorState message={error} onRetry={reload} />}
            {data && !data.data.length && <EmptyState text="No properties here." action={<Link to="/owner/properties/new" className="btn">+ Add Property</Link>} />}
            <div className="grid md:grid-cols-2 gap-4">
                {data?.data.map((p) => <OwnerPropertyCard key={p._id} property={p} onChanged={reload} />)}
            </div>
            <Pagination info={data?.dataInfo} onPage={setPage} />
        </div>
    );
}
