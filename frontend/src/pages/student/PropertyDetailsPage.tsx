import { useParams } from "react-router-dom";
import { PropertyDetailsView } from "../../features/properties/components/PropertyDetailsView";
export function PropertyDetailsPage() {
    const { id } = useParams();
    return id ? <PropertyDetailsView key={id} propertyId={id} /> : null;
}
