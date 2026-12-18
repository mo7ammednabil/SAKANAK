import { Link } from "react-router-dom";
import { ErrorState, ProgressBar, Spinner } from "../../../components/ui";
import { StatCard } from "../../../components/shared/StatCard";
import { PageHeader } from "../../../components/shared/PageHeader";
import { useQuery } from "../../../hooks/useQuery";
import { propertyEndpoints } from "../../../services/endpoints";
import { timeAgo } from "../../../utils/format";
import { useT } from "../../../store/LangContext";

export function DashboardView() {
    const { t } = useT();
    const { data, loading, error, reload } = useQuery(async () => (await propertyEndpoints.dashboard()).data, []);

    if (loading && !data) return <Spinner />;
    if (error) return <ErrorState message={error} onRetry={reload} />;
    if (!data) return null;

    return (
        <div className="space-y-4">
            <PageHeader title={t("Dashboard")} action={<Link to="/owner/properties/new" className="btn">+ {t("Add Property")}</Link>} />
            <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
                <StatCard value={data.properties.total} label="Properties" />
                <StatCard value={data.beds.available} label="Available Beds" />
                <StatCard value={data.beds.occupied} label="Occupied Beds" />
                <StatCard value={data.pendingRequests} label="Pending Requests" />
            </div>
            <div className="card space-y-2">
                <div className="flex justify-between"><b>Occupancy Rate</b><b>{data.occupancyRate}%</b></div>
                <div className="text-sm text-slate-500">{data.beds.occupied} of {data.beds.total} beds filled • {data.beds.pending} reserved (not counted) • target {data.occupancyTarget}%</div>
                <ProgressBar value={data.occupancyRate} />
            </div>
            <div className="card space-y-2">
                <b>Recent activity</b>
                {!data.recentActivity.length && <p className="text-sm text-slate-500">Nothing yet.</p>}
                {data.recentActivity.map((a, i) => (
                    <div key={i} className="flex justify-between gap-3 text-sm"><span>{a.message}</span><span className="text-slate-500 shrink-0">{timeAgo(a.createdAt)}</span></div>
                ))}
            </div>
        </div>
    );
}
