import { EmptyState, ErrorState, Pagination, Spinner } from "../../../components/ui";
import { PageHeader } from "../../../components/shared/PageHeader";
import { useReviewQueue } from "../hooks/useReviewQueue";
import { ReviewQueueCard } from "./ReviewQueueCard";

export function ReviewQueueView() {
    const { data, loading, error, reload, setPage } = useReviewQueue();
    return (
        <div className="space-y-4">
            <PageHeader title="Review queue" />
            {loading && !data && <Spinner />}
            {error && <ErrorState message={error} onRetry={reload} />}
            {data && !data.data.length && <EmptyState text="No listings are waiting for review." />}
            <div className="grid md:grid-cols-2 gap-4">{data?.data.map((item) => <ReviewQueueCard key={item._id} item={item} onDone={reload} />)}</div>
            <Pagination info={data?.dataInfo} onPage={setPage} />
        </div>
    );
}
