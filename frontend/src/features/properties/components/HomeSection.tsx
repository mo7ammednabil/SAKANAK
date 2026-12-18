import { PropertyCard } from "../../../types";
import { PropertyGrid } from "./PropertyGrid";
import { Spinner, EmptyState, ErrorState } from "../../../components/ui";

interface Props { title: string; items: PropertyCard[] | null; loading: boolean; error: string | null; onRetry: () => void; columns?: string }

export function HomeSection({ title, items, loading, error, onRetry, columns }: Props) {
    return (
        <section className="space-y-3">
            <h2 className="text-lg font-semibold">{title}</h2>
            {loading && <Spinner />}
            {error && <ErrorState message={error} onRetry={onRetry} />}
            {items && !items.length && <EmptyState text="Nothing to show yet." />}
            {items && items.length > 0 && <PropertyGrid items={items} basePath="/student/properties" {...(columns ? { columns } : {})} />}
        </section>
    );
}
