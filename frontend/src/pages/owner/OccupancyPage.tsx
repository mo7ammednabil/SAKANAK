import { useParams } from "react-router-dom";
import { OccupancyView } from "../../features/occupancy/components/OccupancyView";
export function OccupancyPage() {
    const { id } = useParams();
    return id ? <OccupancyView key={id} propertyId={id} /> : null;
}
