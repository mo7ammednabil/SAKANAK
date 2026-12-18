import { EmptyState, ErrorState, Pagination, Spinner } from "../../../components/ui";
import { PageHeader } from "../../../components/shared/PageHeader";
import { useExploreFilters } from "../hooks/useExploreFilters";
import { useExplore } from "../hooks/useExplore";
import { ExploreFiltersBar } from "./ExploreFiltersBar";
import { PropertyGrid } from "./PropertyGrid";
import { useT } from "../../../store/LangContext";

export function ExploreView() {
    const { t } = useT();
    const { filters, update, reset, query } = useExploreFilters();
    const { data, loading, error, reload } = useExplore(query);

    return (
        <div className="space-y-4">
            <PageHeader title={t("Explore")} />
            <ExploreFiltersBar filters={filters} onChange={update} onReset={reset} />
            {loading && !data && <Spinner />}
            {error && <ErrorState message={error} onRetry={reload} />}
            {data && !data.data.length && <EmptyState text="No properties match your filters." />}
            {data && data.data.length > 0 && <PropertyGrid items={data.data} basePath="/student/properties" />}
            <Pagination info={data?.dataInfo} onPage={(page) => update({ page })} />
        </div>
    );
}
