import { ErrorState, Spinner } from "../../../components/ui";
import { useOccupancy } from "../hooks/useOccupancy";
import { OccupancySummary } from "./OccupancySummary";
import { RoomBeds } from "./RoomBeds";
import { ExportButton } from "./ExportButton";

export function OccupancyView({ propertyId }: { propertyId: string }) {
    const { data, loading, error, reload } = useOccupancy(propertyId);

    if (loading && !data) return <Spinner />;
    if (error) return <ErrorState message={error} onRetry={reload} />;
    if (!data) return null;

    return (
        <div className="space-y-4">
            <div className="flex justify-end"><ExportButton propertyId={propertyId} /></div>
            <OccupancySummary view={data} />
            {data.rooms.map((room) => (
                <RoomBeds key={room._id} room={room} onChanged={reload} />
            ))}
        </div>
    );
}
