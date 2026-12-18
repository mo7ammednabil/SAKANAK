import { useState } from "react";
import { EmptyState, ErrorState, Pagination, Spinner } from "../../../components/ui";
import { PageHeader } from "../../../components/shared/PageHeader";
import { useQuery } from "../../../hooks/useQuery";
import { favoriteEndpoints } from "../../../services/endpoints";
import { PropertyGrid } from "./PropertyGrid";

export function FavoritesView() {
    const [page, setPage] = useState(1);
    const { data, loading, error, reload } = useQuery(async () => (await favoriteEndpoints.list(page, 9)).data, [page]);
    return (
        <div className="space-y-4">
            <PageHeader title="Saved Properties" />
            {loading && !data && <Spinner />}
            {error && <ErrorState message={error} onRetry={reload} />}
            {data && !data.data.length && <EmptyState text="No favorites yet." />}
            {/* un-saving a card removes it from this list */}
            {data && data.data.length > 0 && <PropertyGrid items={data.data} basePath="/student/properties" onFavoriteChange={(_, isFavorite) => !isFavorite && void reload()} />}
            <Pagination info={data?.dataInfo} onPage={setPage} />
        </div>
    );
}
