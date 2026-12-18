import { useState } from "react";
import { Heart } from "lucide-react";
import { ErrorState, Spinner } from "../../../components/ui";
import { useQuery } from "../../../hooks/useQuery";
import { propertyEndpoints } from "../../../services/endpoints";
import { PropertyGallery } from "./PropertyGallery";
import { PropertyInfo } from "./PropertyInfo";
import { BedPicker } from "./BedPicker";
import { BookingRequestForm } from "./BookingRequestForm";
import { OwnerContactCard } from "./OwnerContactCard";
import { useFavoriteToggle } from "../hooks/useFavoriteToggle";

function SaveToggle({ id, initial }: { id: string; initial: boolean }) {
    const { isFavorite, toggle, busy } = useFavoriteToggle(id, initial);
    return (
        <button onClick={toggle} disabled={busy} className="btn2 py-2"><Heart size={16} fill={isFavorite ? "#163A58" : "none"} /> {isFavorite ? "Saved" : "Save"}</button>
    );
}

export function PropertyDetailsView({ propertyId }: { propertyId: string }) {
    const { data, loading, error, reload } = useQuery(async () => (await propertyEndpoints.details(propertyId)).data, [propertyId]);
    const [bedId, setBedId] = useState("");

    if (loading && !data) return <Spinner />;
    if (error) return <ErrorState message={error} onRetry={reload} />;
    if (!data) return null;

    return (
        <div className="space-y-4 pb-6">
            <PropertyGallery photos={data.photos} title={data.title} />
            <div className="flex justify-end"><SaveToggle id={data._id} initial={data.isFavorite} /></div>
            <PropertyInfo property={data} />
            <BedPicker rooms={data.rooms} value={bedId} onChange={setBedId} />
            <OwnerContactCard property={data} />
            <BookingRequestForm bedId={bedId} onSent={reload} />
        </div>
    );
}
