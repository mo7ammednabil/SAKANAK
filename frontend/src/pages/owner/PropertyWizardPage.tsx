import { useParams } from "react-router-dom";
import { PropertyWizard } from "../../features/owner/components/PropertyWizard";
// the key resets the wizard when the owner moves from /new to /:id/edit
export function PropertyWizardPage() {
    const { id } = useParams();
    return <PropertyWizard key={id ?? "new"} />;
}
